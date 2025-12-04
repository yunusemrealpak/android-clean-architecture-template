# Android Clean Architecture - Flutter Geliştiricileri İçin Kapsamlı Rehber

Bu dokümantasyon, 6 yıllık Flutter deneyimine sahip bir geliştiricinin Android Native (Kotlin + Jetpack Compose) dünyasına geçişini kolaylaştırmak için hazırlanmıştır. Her konsept Flutter karşılığıyla birlikte açıklanacaktır.

---

## İçindekiler

1. [Genel Bakış ve Temel Farklar](#1-genel-bakış-ve-temel-farklar)
2. [Build Sistemi: Gradle vs pubspec.yaml](#2-build-sistemi-gradle-vs-pubspecyaml)
3. [Build-Logic ve Convention Plugins](#3-build-logic-ve-convention-plugins)
4. [Multi-Module Yapısı](#4-multi-module-yapısı)
5. [Dependency Injection: Hilt](#5-dependency-injection-hilt)
6. [Jetpack Compose vs Flutter Widgets](#6-jetpack-compose-vs-flutter-widgets)
7. [State Management: ViewModel + Flow](#7-state-management-viewmodel--flow)
8. [Navigation](#8-navigation)
9. [Network Layer: Retrofit](#9-network-layer-retrofit)
10. [Local Database: Room](#10-local-database-room)
11. [Clean Architecture Detayları](#11-clean-architecture-detayları)
12. [Design System](#12-design-system)
13. [Paket Araştırma ve Ekleme](#13-paket-araştırma-ve-ekleme)
14. [Sık Kullanılan Komutlar](#14-sık-kullanılan-komutlar)
15. [Yeni Feature Ekleme Adımları](#15-yeni-feature-ekleme-adımları)

---

## 1. Genel Bakış ve Temel Farklar

### Flutter vs Android Native Karşılaştırma Tablosu

| Konsept | Flutter | Android (Kotlin) |
|---------|---------|------------------|
| UI Framework | Flutter Widgets | Jetpack Compose |
| Dil | Dart | Kotlin |
| Build Tool | pub / Flutter CLI | Gradle |
| Paket Yönetimi | pubspec.yaml | build.gradle.kts + libs.versions.toml |
| State Management | BLoC, Riverpod, Provider | ViewModel + StateFlow |
| DI | get_it, injectable | Hilt (Dagger) |
| HTTP Client | dio, http | Retrofit + OkHttp |
| JSON Parsing | json_serializable, freezed | Moshi, Gson, Kotlinx Serialization |
| Local DB | drift, hive, sqflite | Room |
| Navigation | go_router, auto_route | Compose Navigation |
| Async | Future, Stream | Coroutines, Flow |

### Proje Yapısı Karşılaştırması

**Flutter:**
```
lib/
├── main.dart
├── src/
│   ├── features/
│   ├── core/
│   └── shared/
└── packages/  (mono-repo ise)
```

**Android (Bu proje):**
```
MyApplication/
├── app/                    # main.dart karşılığı
├── build-logic/            # Flutter'da yok (custom build scripts)
├── core/                   # packages/ altındaki core paketler
│   ├── common/
│   ├── designsystem/
│   └── ...
└── feature/                # features/ karşılığı
    ├── home/
    └── auth/
```

---

## 2. Build Sistemi: Gradle vs pubspec.yaml

### Flutter'da Nasıldı?

```yaml
# pubspec.yaml
name: my_app
dependencies:
  flutter:
    sdk: flutter
  dio: ^5.0.0
  get_it: ^7.6.0

dev_dependencies:
  build_runner: ^2.4.0
```

### Android'de Nasıl?

Android'de **Gradle** build sistemi kullanılır. İki önemli dosya türü var:

#### 2.1. `settings.gradle.kts` - Proje Ayarları

```kotlin
// settings.gradle.kts (Projenin ana ayar dosyası)
pluginManagement {
    includeBuild("build-logic")  // Custom plugin'leri dahil et
    repositories {
        google()           // Google Maven repo (AndroidX, Compose, vs.)
        mavenCentral()     // Genel Java/Kotlin kütüphaneleri
        gradlePluginPortal() // Gradle plugin'leri
    }
}

rootProject.name = "MyApplication"

// Modülleri dahil et (Flutter'da packages/ altına paket eklemek gibi)
include(":app")
include(":core:common")
include(":core:designsystem")
include(":feature:home")
```

**Flutter karşılığı:** `melos.yaml` veya `pubspec.yaml`'daki `path` dependency'leri

#### 2.2. `build.gradle.kts` - Modül Build Dosyası

Her modülün kendi `build.gradle.kts` dosyası var. Bu, Flutter'da her paketin kendi `pubspec.yaml` dosyası olması gibi.

```kotlin
// app/build.gradle.kts
plugins {
    id("myapp.android.application.compose")  // Custom plugin
    id("myapp.android.hilt")                  // Hilt DI plugin
}

android {
    namespace = "com.example.myapplication"  // Unique identifier

    defaultConfig {
        applicationId = "com.example.myapplication"  // Bundle ID gibi
        versionCode = 1
        versionName = "1.0.0"
    }
}

dependencies {
    // Modül bağımlılıkları (Flutter'da path dependency gibi)
    implementation(project(":core:common"))
    implementation(project(":feature:home"))

    // Harici kütüphaneler
    implementation(libs.hilt.android)  // Version catalog'dan
}
```

#### 2.3. Version Catalog (`gradle/libs.versions.toml`)

Bu dosya Flutter'daki `pubspec.yaml`'ın dependency kısmına benzer ama daha organize:

```toml
[versions]
kotlin = "2.0.21"
hilt = "2.53.1"
retrofit = "2.11.0"

[libraries]
# Format: grup-isim = { group = "...", name = "...", version.ref = "..." }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
retrofit-core = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }

[bundles]
# Birden fazla kütüphaneyi grupla (Flutter'da yok)
network = ["retrofit-core", "retrofit-converter-moshi", "okhttp-core"]

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
```

**Kullanımı:**
```kotlin
dependencies {
    implementation(libs.hilt.android)     // Tek kütüphane
    implementation(libs.bundles.network)  // Bundle (grup)
}
```

---

## 3. Build-Logic ve Convention Plugins

### Bu Ne? Flutter'da Var mı?

**Flutter'da doğrudan karşılığı yok.** Ama konsept olarak şöyle düşünebilirsin:

Flutter'da her pakette aynı `analysis_options.yaml`, aynı test setup'ı, aynı dependency'leri tekrar tekrar yazıyorsun. Android'de **Convention Plugins** ile bu tekrarı önlüyoruz.

### Neden Gerekli?

10 modülün olduğunu düşün. Her birinde:
- minSdk, targetSdk, compileSdk ayarları
- Kotlin versiyonu
- Compose konfigürasyonu
- Hilt setup'ı

Bunları her modülde tekrar yazmak yerine, bir kez tanımlayıp kullanıyoruz.

### `build-logic/` Dizin Yapısı

```
build-logic/
├── convention/
│   ├── build.gradle.kts          # Plugin'in kendi build dosyası
│   └── src/main/kotlin/
│       ├── AndroidApplicationConventionPlugin.kt
│       ├── AndroidLibraryConventionPlugin.kt
│       ├── AndroidFeatureConventionPlugin.kt
│       ├── AndroidHiltConventionPlugin.kt
│       ├── KotlinAndroid.kt      # Ortak Kotlin ayarları
│       └── AndroidCompose.kt     # Ortak Compose ayarları
└── settings.gradle.kts
```

### Convention Plugin Örneği

```kotlin
// AndroidLibraryConventionPlugin.kt
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Plugin'leri uygula
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.android")
            }

            // Android ayarlarını yapılandır
            extensions.configure<LibraryExtension> {
                compileSdk = 35
                defaultConfig.minSdk = 26
                defaultConfig.targetSdk = 35
                // ... diğer ayarlar
            }
        }
    }
}
```

### Plugin Kullanımı

```kotlin
// feature/home/build.gradle.kts
plugins {
    id("myapp.android.feature")  // Tek satırda: Library + Compose + Hilt + ortak dependency'ler
}

android {
    namespace = "com.example.myapplication.feature.home"
}

// Artık minSdk, Compose setup, Hilt setup vs. yazmana gerek yok!
```

### Plugin'ler Ne Yapıyor?

| Plugin | İçeriği |
|--------|---------|
| `myapp.android.application` | Android app ayarları (compileSdk, minSdk, Kotlin) |
| `myapp.android.application.compose` | App + Compose konfigürasyonu |
| `myapp.android.library` | Android library ayarları |
| `myapp.android.library.compose` | Library + Compose |
| `myapp.android.feature` | Library + Compose + Hilt + ortak dependency'ler (domain, ui, designsystem) |
| `myapp.android.hilt` | Hilt DI setup (KSP compiler dahil) |

---

## 4. Multi-Module Yapısı

### Flutter'da Nasıldı?

```
packages/
├── core/
│   ├── pubspec.yaml
│   └── lib/core.dart
├── features/
│   └── auth/
│       ├── pubspec.yaml
│       └── lib/auth.dart
```

### Android'de Nasıl?

Aynı mantık ama Gradle modülleri olarak:

```
core/
├── common/
│   ├── build.gradle.kts
│   └── src/main/kotlin/...
├── designsystem/
│   ├── build.gradle.kts
│   └── src/main/kotlin/...
feature/
├── home/
│   ├── build.gradle.kts
│   └── src/main/kotlin/...
```

### Feature-First Modül Yapısı

Bu projede **Feature-First Clean Architecture** kullanılmaktadır. Her feature kendi data, domain ve presentation katmanlarını içerir:

```
feature/
├── home/
│   ├── data/
│   │   ├── datasource/      # UserLocalDataSource
│   │   ├── di/              # HomeDataModule (Hilt)
│   │   ├── mapper/          # Entity <-> Domain mappers
│   │   └── repository/      # UserRepositoryImpl
│   ├── domain/
│   │   ├── model/           # User domain model
│   │   ├── repository/      # UserRepository interface
│   │   └── usecase/         # GetUsersUseCase
│   └── presentation/
│       ├── home/            # HomeScreen, HomeViewModel
│       └── navigation/      # HomeNavigation
└── auth/
    ├── data/                # Auth data layer
    ├── domain/              # Auth domain layer
    └── presentation/        # Login, Register screens
```

### Modül Bağımlılık Grafiği

```
app
 ├── feature:home
 │    ├── core:ui
 │    ├── core:designsystem
 │    ├── core:database         # Room entities, DAOs
 │    ├── core:domain           # UseCase base classes
 │    └── core:common           # Result, AppException, BaseViewModel
 ├── feature:auth
 │    └── (aynı core bağımlılıkları)
 └── core:network               # Retrofit, interceptors
```

### Modüller Arası Bağımlılık

```kotlin
// feature/home/build.gradle.kts
dependencies {
    // Flutter'daki path dependency karşılığı:
    // path: ../../../packages/core
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
}
```

---

## 5. Dependency Injection: Hilt

### Flutter'da Nasıldı?

**get_it + injectable:**
```dart
// injection.dart
final getIt = GetIt.instance;

@InjectableInit()
void configureDependencies() => getIt.init();

// service.dart
@lazySingleton
class ApiService {
  final Dio dio;
  ApiService(this.dio);
}

// Kullanım
final apiService = getIt<ApiService>();
```

**Riverpod:**
```dart
final apiServiceProvider = Provider((ref) => ApiService(ref.read(dioProvider)));
```

### Android'de Hilt Nasıl Çalışır?

Hilt, Google'ın resmi DI çözümü. Dagger üzerine kurulu ama çok daha kolay.

#### 5.1. Application Sınıfı

```kotlin
// MyApplication.kt
@HiltAndroidApp  // Bu annotation zorunlu!
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Uygulama başlangıç işlemleri
    }
}
```

**Flutter karşılığı:** `main.dart`'taki `configureDependencies()` çağrısı

#### 5.2. Module Tanımlama

```kotlin
// di/NetworkModule.kt
@Module
@InstallIn(SingletonComponent::class)  // Singleton scope
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.example.com")
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}
```

**Flutter karşılığı (get_it):**
```dart
getIt.registerLazySingleton<Retrofit>(() => Retrofit(...));
getIt.registerLazySingleton<ApiService>(() => ApiService(getIt<Retrofit>()));
```

#### 5.3. Interface Binding

```kotlin
// di/DataModule.kt
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository  // Interface'e implementation bind et
}
```

**Flutter karşılığı:**
```dart
getIt.registerLazySingleton<UserRepository>(() => UserRepositoryImpl(getIt()));
```

#### 5.4. Constructor Injection

```kotlin
// repository/UserRepositoryImpl.kt
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,     // Otomatik inject
    private val userDao: UserDao,           // Otomatik inject
) : UserRepository {
    // ...
}
```

**Flutter karşılığı (injectable):**
```dart
@LazySingleton(as: UserRepository)
class UserRepositoryImpl implements UserRepository {
  final ApiService apiService;
  final UserDao userDao;

  UserRepositoryImpl(this.apiService, this.userDao);
}
```

#### 5.5. ViewModel'e Injection

```kotlin
// screen/HomeViewModel.kt
@HiltViewModel  // Bu annotation zorunlu!
class HomeViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
) : ViewModel() {
    // ...
}
```

#### 5.6. Activity/Fragment'ta Kullanım

```kotlin
@AndroidEntryPoint  // Activity için zorunlu
class MainActivity : ComponentActivity() {
    // ...
}
```

### Hilt Scope'ları

| Scope | Yaşam Süresi | Flutter Karşılığı |
|-------|--------------|-------------------|
| `@Singleton` | App ömrü boyunca | `registerLazySingleton` |
| `@ActivityScoped` | Activity ömrü boyunca | - |
| `@ViewModelScoped` | ViewModel ömrü boyunca | ViewModel Provider scope |
| `@ActivityRetainedScoped` | Configuration change'lerde korunur | - |

### Hilt Dosya Yapısı

```
core/
├── network/
│   └── di/
│       └── NetworkModule.kt    # Network DI
├── database/
│   └── di/
│       └── DatabaseModule.kt   # Database DI
└── data/
    └── di/
        └── DataModule.kt       # Repository bindings
```

---

## 6. Jetpack Compose vs Flutter Widgets

### Temel Syntax Karşılaştırması

**Flutter:**
```dart
class MyWidget extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Container(
      padding: EdgeInsets.all(16),
      child: Column(
        children: [
          Text('Hello', style: TextStyle(fontSize: 24)),
          SizedBox(height: 8),
          ElevatedButton(
            onPressed: () {},
            child: Text('Click'),
          ),
        ],
      ),
    );
  }
}
```

**Compose:**
```kotlin
@Composable
fun MyComposable() {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Hello",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { }) {
            Text("Click")
        }
    }
}
```

### Widget/Composable Karşılıkları

| Flutter Widget | Compose Composable |
|---------------|-------------------|
| `Container` | `Box` |
| `Column` | `Column` |
| `Row` | `Row` |
| `Stack` | `Box` (children üst üste) |
| `ListView` | `LazyColumn` |
| `GridView` | `LazyVerticalGrid` |
| `Padding` | `Modifier.padding()` |
| `SizedBox` | `Spacer` veya `Modifier.size()` |
| `Expanded` | `Modifier.weight(1f)` |
| `Center` | `Box(contentAlignment = Alignment.Center)` |
| `GestureDetector` | `Modifier.clickable()` |
| `InkWell` | `Modifier.clickable()` (ripple efekti var) |
| `Scaffold` | `Scaffold` |
| `AppBar` | `TopAppBar` |
| `TextField` | `TextField` veya `OutlinedTextField` |
| `Image.network` | `AsyncImage` (Coil) |
| `CircularProgressIndicator` | `CircularProgressIndicator` |

### Modifier Sistemi (Flutter'dan Farklı!)

Flutter'da widget'ları sararız:
```dart
Padding(
  padding: EdgeInsets.all(16),
  child: Container(
    width: 100,
    height: 100,
    color: Colors.red,
    child: Text('Hi'),
  ),
)
```

Compose'da **Modifier chain** kullanırız:
```kotlin
Box(
    modifier = Modifier
        .padding(16.dp)
        .size(100.dp)
        .background(Color.Red)
) {
    Text("Hi")
}
```

### State Yönetimi (Widget İçinde)

**Flutter:**
```dart
class Counter extends StatefulWidget {
  @override
  _CounterState createState() => _CounterState();
}

class _CounterState extends State<Counter> {
  int count = 0;

  @override
  Widget build(BuildContext context) {
    return TextButton(
      onPressed: () => setState(() => count++),
      child: Text('Count: $count'),
    );
  }
}
```

**Compose:**
```kotlin
@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }

    TextButton(onClick = { count++ }) {
        Text("Count: $count")
    }
}
```

### remember vs State

| Flutter | Compose | Açıklama |
|---------|---------|----------|
| `StatefulWidget` | `remember { mutableStateOf() }` | Recomposition'da korunan state |
| Widget tree rebuild | Recomposition | UI güncelleme mekanizması |
| `setState()` | State değişikliği otomatik trigger | Recomposition tetikleme |

### LazyColumn (ListView Karşılığı)

**Flutter:**
```dart
ListView.builder(
  itemCount: users.length,
  itemBuilder: (context, index) {
    final user = users[index];
    return ListTile(
      key: ValueKey(user.id),
      title: Text(user.name),
    );
  },
)
```

**Compose:**
```kotlin
LazyColumn {
    items(
        items = users,
        key = { it.id }  // Flutter'daki key
    ) { user ->
        ListItem(
            headlineContent = { Text(user.name) }
        )
    }
}
```

---

## 7. State Management: ViewModel + Flow

### Flutter'da BLoC vs Android'de ViewModel

**Flutter BLoC:**
```dart
// State
abstract class UserState {}
class UserLoading extends UserState {}
class UserLoaded extends UserState {
  final List<User> users;
  UserLoaded(this.users);
}
class UserError extends UserState {
  final String message;
  UserError(this.message);
}

// BLoC
class UserBloc extends Bloc<UserEvent, UserState> {
  UserBloc() : super(UserLoading()) {
    on<LoadUsers>(_onLoadUsers);
  }

  Future<void> _onLoadUsers(LoadUsers event, Emitter<UserState> emit) async {
    emit(UserLoading());
    try {
      final users = await userRepository.getUsers();
      emit(UserLoaded(users));
    } catch (e) {
      emit(UserError(e.toString()));
    }
  }
}
```

**Android ViewModel:**
```kotlin
// State (data class olarak)
data class UserUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null,
)

// ViewModel
@HiltViewModel
class UserViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            getUsersUseCase()
                .collect { result ->
                    when (result) {
                        is Result.Success -> {
                            _uiState.update {
                                it.copy(isLoading = false, users = result.data)
                            }
                        }
                        is Result.Error -> {
                            _uiState.update {
                                it.copy(isLoading = false, error = result.exception.message)
                            }
                        }
                        is Result.Loading -> {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }
        }
    }
}
```

### Stream vs Flow

| Flutter Stream | Kotlin Flow |
|---------------|-------------|
| `Stream<T>` | `Flow<T>` |
| `StreamController` | `MutableStateFlow` / `MutableSharedFlow` |
| `BehaviorSubject` (rxdart) | `StateFlow` (son değeri tutar) |
| `PublishSubject` (rxdart) | `SharedFlow` (replay yok) |
| `stream.listen()` | `flow.collect()` |
| `StreamBuilder` | `collectAsStateWithLifecycle()` |

### UI'da State Dinleme

**Flutter:**
```dart
BlocBuilder<UserBloc, UserState>(
  builder: (context, state) {
    if (state is UserLoading) {
      return CircularProgressIndicator();
    } else if (state is UserLoaded) {
      return UserList(users: state.users);
    } else if (state is UserError) {
      return ErrorWidget(message: state.message);
    }
    return SizedBox();
  },
)
```

**Compose:**
```kotlin
@Composable
fun UserScreen(viewModel: UserViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        uiState.isLoading -> CircularProgressIndicator()
        uiState.error != null -> ErrorContent(message = uiState.error!!)
        else -> UserList(users = uiState.users)
    }
}
```

### One-Time Events (Snackbar, Navigation)

**Flutter:**
```dart
// BLoC Listener
BlocListener<UserBloc, UserState>(
  listener: (context, state) {
    if (state is UserError) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(state.message)),
      );
    }
  },
  child: ...
)
```

**Android (SharedFlow ile):**
```kotlin
// ViewModel
sealed interface UserEvent {
    data class ShowError(val message: String) : UserEvent
    data object NavigateToDetail : UserEvent
}

private val _events = MutableSharedFlow<UserEvent>()
val events: SharedFlow<UserEvent> = _events.asSharedFlow()

// Event gönderme
viewModelScope.launch {
    _events.emit(UserEvent.ShowError("Hata oluştu"))
}

// UI'da dinleme
@Composable
fun UserScreen(viewModel: UserViewModel = hiltViewModel()) {
    val snackbarHostState = remember { SnackbarHostState() }

    // collectAsEffect kullanımı (core:ui'dan)
    viewModel.events.collectAsEffect { event ->
        when (event) {
            is UserEvent.ShowError -> {
                snackbarHostState.showSnackbar(event.message)
            }
            is UserEvent.NavigateToDetail -> {
                // navigate
            }
        }
    }
}
```

### BaseViewModel Pattern (Bu Projede)

```kotlin
// core/common/base/BaseViewModel.kt
abstract class BaseViewModel<State : UiState, Event : UiEvent> : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<State> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    protected val currentState: State get() = _uiState.value

    // State güncelleme (copy ile)
    protected fun updateState(reducer: State.() -> State) {
        _uiState.value = currentState.reducer()
    }

    // Event gönderme
    protected fun sendEvent(event: Event) {
        viewModelScope.launch { _events.emit(event) }
    }

    abstract fun initialState(): State
}
```

**Kullanımı:**
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
) : BaseViewModel<HomeUiState, HomeEvent>() {

    override fun initialState() = HomeUiState()

    fun loadUsers() {
        updateState { copy(isLoading = true) }
        // ...
        sendEvent(HomeEvent.ShowError("message"))
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
) : UiState

sealed interface HomeEvent : UiEvent {
    data class ShowError(val message: String) : HomeEvent
}
```

---

## 8. Navigation

### Flutter'da Nasıldı?

**go_router:**
```dart
final router = GoRouter(
  routes: [
    GoRoute(
      path: '/login',
      builder: (context, state) => LoginScreen(),
    ),
    GoRoute(
      path: '/home',
      builder: (context, state) => HomeScreen(),
    ),
    GoRoute(
      path: '/user/:id',
      builder: (context, state) {
        final id = state.pathParameters['id']!;
        return UserDetailScreen(userId: id);
      },
    ),
  ],
);

// Kullanım
context.go('/home');
context.push('/user/123');
```

### Android Compose Navigation

#### 8.1. NavHost Tanımlama

```kotlin
// app/navigation/AppNavHost.kt
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = "login",
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        // Route tanımlamaları
        composable(route = "login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable(route = "home") {
            HomeScreen()
        }

        // Parametreli route
        composable(
            route = "user/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            UserDetailScreen(userId = userId)
        }
    }
}
```

#### 8.2. Feature-Based Navigation (Bu Projede)

Her feature kendi navigation dosyasına sahip:

```kotlin
// feature/home/navigation/HomeNavigation.kt
const val HOME_ROUTE = "home"

// Extension function: NavController'a navigasyon ekleme
fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(HOME_ROUTE, navOptions)
}

// NavGraphBuilder extension: Route tanımlama
fun NavGraphBuilder.homeScreen(
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    composable(route = HOME_ROUTE) {
        HomeRoute(
            onNavigateToProfile = onNavigateToProfile,
            onNavigateToSettings = onNavigateToSettings,
        )
    }
}
```

**AppNavHost'ta kullanımı:**
```kotlin
NavHost(...) {
    homeScreen(
        onNavigateToProfile = { navController.navigate("profile") },
        onNavigateToSettings = { navController.navigate("settings") },
    )

    authGraph(
        onLoginSuccess = { navController.navigateToHome() },
        navController = navController,
    )
}
```

#### 8.3. Nested Navigation Graph

**Flutter:**
```dart
ShellRoute(
  builder: (context, state, child) => MainShell(child: child),
  routes: [
    GoRoute(path: '/home', ...),
    GoRoute(path: '/profile', ...),
  ],
)
```

**Compose:**
```kotlin
// feature/auth/navigation/AuthNavigation.kt
fun NavGraphBuilder.authGraph(
    onLoginSuccess: () -> Unit,
    navController: NavController,
) {
    navigation(
        startDestination = "login",
        route = "auth_graph",  // Nested graph route
    ) {
        composable("login") {
            LoginScreen(onLoginSuccess = onLoginSuccess)
        }
        composable("register") {
            RegisterScreen(onRegisterSuccess = onLoginSuccess)
        }
    }
}
```

---

## 9. Network Layer: Retrofit

### Flutter'da Nasıldı?

**Dio:**
```dart
final dio = Dio(BaseOptions(
  baseUrl: 'https://api.example.com',
  headers: {'Authorization': 'Bearer $token'},
));

// Interceptor
dio.interceptors.add(InterceptorsWrapper(
  onRequest: (options, handler) {
    print('Request: ${options.uri}');
    handler.next(options);
  },
  onError: (error, handler) {
    if (error.response?.statusCode == 401) {
      // Token refresh
    }
    handler.next(error);
  },
));

// API call
Future<List<User>> getUsers() async {
  final response = await dio.get('/users');
  return (response.data as List).map((e) => User.fromJson(e)).toList();
}
```

### Android'de Retrofit

#### 9.1. API Interface Tanımlama

```kotlin
// core/network/api/UserApi.kt
interface UserApi {

    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: String): UserDto

    @POST("users")
    suspend fun createUser(@Body user: CreateUserRequest): UserDto

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") userId: String,
        @Body user: UpdateUserRequest
    ): UserDto

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") userId: String)

    // Query parameters
    @GET("users")
    suspend fun searchUsers(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): PaginatedResponse<UserDto>

    // Headers
    @GET("protected/resource")
    @Headers("Cache-Control: no-cache")
    suspend fun getProtectedResource(): Response
}
```

#### 9.2. DTO (Data Transfer Object)

```kotlin
// core/network/model/UserDto.kt
@JsonClass(generateAdapter = true)  // Moshi annotation
data class UserDto(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String,
    @Json(name = "full_name") val fullName: String,  // API'daki snake_case -> camelCase
    @Json(name = "avatar_url") val avatarUrl: String?,
    @Json(name = "created_at") val createdAt: String,
)
```

**Flutter karşılığı (freezed/json_serializable):**
```dart
@freezed
class UserDto with _$UserDto {
  factory UserDto({
    required String id,
    required String email,
    @JsonKey(name: 'full_name') required String fullName,
    @JsonKey(name: 'avatar_url') String? avatarUrl,
    @JsonKey(name: 'created_at') required String createdAt,
  }) = _UserDto;

  factory UserDto.fromJson(Map<String, dynamic> json) => _$UserDtoFromJson(json);
}
```

#### 9.3. Interceptor'lar

```kotlin
// core/network/interceptor/AuthInterceptor.kt
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenProvider: AuthTokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val token = tokenProvider.getAccessToken()

        return if (token != null) {
            val newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }
}
```

```kotlin
// core/network/interceptor/NetworkInterceptor.kt
@Singleton
class NetworkInterceptor @Inject constructor(
    @ApplicationContext private val context: Context,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!isNetworkAvailable()) {
            throw AppException.Network.NoConnection()
        }
        return chain.proceed(chain.request())
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
```

#### 9.4. DI ile Setup

```kotlin
// core/network/di/NetworkModule.kt
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        networkInterceptor: NetworkInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(networkInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi,
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }
}
```

---

## 10. Local Database: Room

### Flutter'da Nasıldı?

**Drift (moor):**
```dart
@DataClassName('User')
class Users extends Table {
  IntColumn get id => integer().autoIncrement()();
  TextColumn get email => text()();
  TextColumn get name => text()();
  DateTimeColumn get createdAt => dateTime()();
}

@DriftDatabase(tables: [Users])
class AppDatabase extends _$AppDatabase {
  AppDatabase() : super(...)

  Future<List<User>> getAllUsers() => select(users).get();
  Stream<List<User>> watchAllUsers() => select(users).watch();
  Future<int> insertUser(UsersCompanion user) => into(users).insert(user);
}
```

### Android'de Room

#### 10.1. Entity (Tablo) Tanımlama

```kotlin
// core/database/entity/UserEntity.kt
@Entity(tableName = "users")  // Tablo adı
data class UserEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "email")
    val email: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?,

    @ColumnInfo(name = "created_at")
    val createdAt: Date,  // TypeConverter gerekli
)
```

#### 10.2. DAO (Data Access Object)

```kotlin
// core/database/dao/UserDao.kt
@Dao
interface UserDao {

    // SELECT - Flow döner (reactive)
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    // SELECT - Suspend (one-shot)
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserByIdOneShot(userId: String): UserEntity?

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    // UPSERT (Insert or Update)
    @Upsert
    suspend fun upsertUser(user: UserEntity)

    // UPDATE
    @Update
    suspend fun updateUser(user: UserEntity)

    // DELETE
    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}
```

#### 10.3. TypeConverter

```kotlin
// core/database/converter/DateConverter.kt
class DateConverter {

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
```

#### 10.4. Database Sınıfı

```kotlin
// core/database/AppDatabase.kt
@Database(
    entities = [
        UserEntity::class,
        // Diğer entity'ler...
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "myapp_database"
    }
}
```

#### 10.5. DI ile Setup

```kotlin
// core/database/di/DatabaseModule.kt
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME,
        )
            .fallbackToDestructiveMigration()  // Migration yoksa DB'yi sil
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }
}
```

---

## 11. Clean Architecture Detayları

### Feature-First Katman Yapısı

Bu projede **Feature-First Clean Architecture** kullanılmaktadır. Her feature kendi Clean Architecture katmanlarını içerir:

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Feature Module                               │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                    Presentation Layer                        │   │
│  │  (presentation/screen, presentation/navigation)              │   │
│  ├─────────────────────────────────────────────────────────────┤   │
│  │                      Domain Layer                            │   │
│  │  (domain/model, domain/repository, domain/usecase)          │   │
│  ├─────────────────────────────────────────────────────────────┤   │
│  │                       Data Layer                             │   │
│  │  (data/datasource, data/repository, data/mapper, data/di)   │   │
│  └─────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────────┐
│                       Core Modules (Shared)                          │
│  ┌────────────┐ ┌────────────┐ ┌────────────┐ ┌─────────────────┐  │
│  │core:common │ │core:domain │ │core:database│ │core:designsystem│  │
│  │(Result,    │ │(UseCase    │ │(Room DAOs,  │ │(Theme,          │  │
│  │BaseVM)     │ │base)       │ │Entities)    │ │Components)      │  │
│  └────────────┘ └────────────┘ └────────────┘ └─────────────────┘  │
└─────────────────────────────────────────────────────────────────────┘
```

### Bağımlılık Kuralı

- **Domain** hiçbir şeye bağımlı değil (pure Kotlin)
- **Data** sadece Domain'e ve Framework'e (Room, Retrofit) bağımlı
- **Presentation** sadece Domain'e bağımlı
- **Core modüller** paylaşılan altyapı sağlar (UseCase base, Room entities, UI components)

### 11.1. Domain Layer

Her feature kendi domain modelleri, repository interface'leri ve use case'lerini içerir.

#### Model (Entity)

```kotlin
// feature/home/domain/model/User.kt
data class User(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String?,
    val createdAt: Date,
    val updatedAt: Date,
) {
    // Computed property
    val displayName: String
        get() = name.ifBlank { email.substringBefore("@") }
}

// feature/auth/domain/model/AuthModels.kt
data class Credentials(
    val email: String,
    val password: String,
)

data class AuthSession(
    val userId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
)
```

#### Repository Interface

```kotlin
// feature/home/domain/repository/UserRepository.kt
interface UserRepository {
    fun getUsers(): Flow<Result<List<User>>>
    fun getUserById(userId: String): Flow<Result<User>>
    suspend fun refreshUsers(): Result<Unit>
    fun searchUsers(query: String): Flow<Result<List<User>>>
}

// feature/auth/domain/repository/AuthRepository.kt
interface AuthRepository {
    suspend fun login(credentials: Credentials): Result<AuthSession>
    suspend fun register(data: RegistrationData): Result<AuthSession>
    suspend fun logout(): Result<Unit>
    fun getAuthSession(): Flow<AuthSession?>
}
```

#### Use Case

```kotlin
// feature/home/domain/usecase/GetUsersUseCase.kt
class GetUsersUseCase @Inject constructor(
    private val userRepository: UserRepository,
    @Dispatcher(AppDispatchers.IO) dispatcher: CoroutineDispatcher,
) : NoParamFlowUseCase<List<User>>(dispatcher) {

    override fun execute(): Flow<Result<List<User>>> {
        return userRepository.getUsers()
    }
}

// feature/auth/domain/usecase/LoginUseCase.kt
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthSession> {
        // Validation
        if (email.isBlank()) {
            return Result.Error(AppException.Validation.EmptyField("Email"))
        }
        if (password.isBlank()) {
            return Result.Error(AppException.Validation.EmptyField("Password"))
        }

        return withContext(dispatcher) {
            authRepository.login(Credentials(email, password))
        }
    }
}
```

### 11.2. Data Layer

Her feature kendi data source'larını, repository implementasyonlarını ve mapper'larını içerir.

#### Mapper

```kotlin
// feature/home/data/mapper/UserMapper.kt
fun UserEntity.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun List<UserEntity>.toDomainList(): List<User> = map { it.toDomain() }
```

#### Repository Implementation

```kotlin
// core/data/repository/UserRepositoryImpl.kt
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val localDataSource: UserLocalDataSource,
    private val remoteDataSource: UserRemoteDataSource,  // Varsa
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) : UserRepository {

    override fun getUsers(): Flow<Result<List<User>>> {
        return localDataSource.getAllUsers()
            .map { entities ->
                Result.Success(entities.toDomainList())
            }
            .catch { e ->
                emit(Result.Error(e.toAppException()))
            }
            .flowOn(dispatcher)
    }

    override suspend fun updateUser(user: User): Result<User> = withContext(dispatcher) {
        try {
            localDataSource.updateUser(user.toEntity())
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e.toAppException())
        }
    }
}
```

### 11.3. Result Type

```kotlin
// core/common/result/Result.kt
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: AppException) : Result<Nothing>()
    data object Loading : Result<Nothing>()

    // Helper extensions
    fun getOrNull(): T? = (this as? Success)?.data

    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (AppException) -> Unit): Result<T> {
        if (this is Error) action(exception)
        return this
    }
}
```

### 11.4. AppException

```kotlin
// core/common/result/AppException.kt
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause) {

    sealed class Network(message: String) : AppException(message) {
        data class NoConnection(override val cause: Throwable? = null) :
            Network("No internet connection")
        data class Timeout(override val cause: Throwable? = null) :
            Network("Connection timed out")
        data class ServerError(val code: Int, override val message: String) :
            Network(message)
        data class Unauthorized(override val message: String = "Unauthorized") :
            Network(message)
    }

    sealed class Local(message: String) : AppException(message) {
        data class DatabaseError(override val message: String, override val cause: Throwable?) :
            Local(message)
    }

    data class Unknown(override val message: String, override val cause: Throwable?) :
        AppException(message)
}
```

---

## 12. Design System

### Flutter'da Nasıldı?

```dart
// theme.dart
class AppTheme {
  static ThemeData light = ThemeData(
    primaryColor: AppColors.primary,
    textTheme: AppTextTheme.textTheme,
    // ...
  );
}

// colors.dart
class AppColors {
  static const primary = Color(0xFF006874);
  static const secondary = Color(0xFF4A6365);
  // ...
}

// Kullanım
Theme.of(context).primaryColor
AppColors.primary
```

### Android'de Design System

#### 12.1. Color Tokens

```kotlin
// core/designsystem/theme/Color.kt
object AppColors {
    // Primary
    val Primary40 = Color(0xFF006874)
    val Primary80 = Color(0xFF53D9EC)
    val Primary90 = Color(0xFFA2EEFF)

    // Neutral
    val Neutral10 = Color(0xFF191C1D)
    val Neutral90 = Color(0xFFE1E3E3)
    val Neutral99 = Color(0xFFFAFDFD)

    // Semantic
    val Success = Color(0xFF2E7D32)
    val Warning = Color(0xFFF9A825)
    val Error = Color(0xFFBA1A1A)
}

// Light theme colors
internal val LightPrimary = AppColors.Primary40
internal val LightOnPrimary = AppColors.White
internal val LightBackground = AppColors.Neutral99
// ...

// Dark theme colors
internal val DarkPrimary = AppColors.Primary80
internal val DarkOnPrimary = AppColors.Primary20
internal val DarkBackground = AppColors.Neutral10
// ...
```

#### 12.2. Typography

```kotlin
// core/designsystem/theme/Type.kt
val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    // ...
)
```

#### 12.3. Spacing (Custom Token)

```kotlin
// core/designsystem/theme/Spacing.kt
@Immutable
data class AppSpacing(
    val none: Dp = 0.dp,
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
)

val LocalSpacing = staticCompositionLocalOf { AppSpacing() }
```

#### 12.4. Theme Composable

```kotlin
// core/designsystem/theme/Theme.kt
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalSpacing provides AppSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppMaterialShapes,
            content = content,
        )
    }
}

// Extension object for custom tokens
object AppTheme {
    val spacing: AppSpacing
        @Composable
        get() = LocalSpacing.current
}
```

#### 12.5. Kullanım

```kotlin
@Composable
fun MyScreen() {
    // Material theme colors
    val primaryColor = MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.background

    // Material typography
    Text(
        text = "Title",
        style = MaterialTheme.typography.headlineMedium
    )

    // Custom spacing
    Spacer(modifier = Modifier.height(AppTheme.spacing.medium))

    Column(
        modifier = Modifier.padding(AppTheme.spacing.large)
    ) {
        // ...
    }
}
```

#### 12.6. Reusable Components

```kotlin
// core/designsystem/component/Button.kt
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(text = text)
    }
}

// Kullanım
AppButton(
    text = "Click Me",
    onClick = { /* ... */ }
)
```

---

## 13. Paket Araştırma ve Ekleme

### Paket Nereden Bulunur?

| Platform | URL |
|----------|-----|
| **Maven Central** | https://search.maven.org/ |
| **Google Maven** | https://maven.google.com/web/index.html |
| **GitHub** | Kütüphanenin README'si |
| **Android Developers** | https://developer.android.com/jetpack |

### Paket Ekleme Adımları

#### Adım 1: Version Catalog'a Ekle

```toml
# gradle/libs.versions.toml

[versions]
coil = "2.7.0"  # Versiyon tanımla

[libraries]
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
```

#### Adım 2: Modül'e Dependency Ekle

```kotlin
// feature/home/build.gradle.kts
dependencies {
    implementation(libs.coil.compose)
}
```

#### Adım 3: Sync Gradle

Android Studio'da "Sync Now" butonuna bas veya:
```bash
./gradlew build --refresh-dependencies
```

### Örnek: Yeni Kütüphane Ekleme (Lottie)

1. **Maven'da ara:** "lottie compose" → `com.airbnb.android:lottie-compose`

2. **Version catalog'a ekle:**
```toml
[versions]
lottie = "6.3.0"

[libraries]
lottie-compose = { group = "com.airbnb.android", name = "lottie-compose", version.ref = "lottie" }
```

3. **İlgili modüle ekle:**
```kotlin
// core/designsystem/build.gradle.kts
dependencies {
    implementation(libs.lottie.compose)
}
```

4. **Kullan:**
```kotlin
@Composable
fun LoadingAnimation() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.loading_animation)
    )
    LottieAnimation(composition = composition)
}
```

### Gradle Plugin Ekleme

```toml
# gradle/libs.versions.toml
[plugins]
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

```kotlin
// build.gradle.kts (root)
plugins {
    alias(libs.plugins.kotlin.serialization) apply false
}

// Modül build.gradle.kts
plugins {
    alias(libs.plugins.kotlin.serialization)
}
```

---

## 14. Sık Kullanılan Komutlar

| Komut | Açıklama | Flutter Karşılığı |
|-------|----------|-------------------|
| `./gradlew assembleDebug` | Debug APK oluştur | `flutter build apk --debug` |
| `./gradlew assembleRelease` | Release APK oluştur | `flutter build apk --release` |
| `./gradlew clean` | Build cache temizle | `flutter clean` |
| `./gradlew test` | Unit testleri çalıştır | `flutter test` |
| `./gradlew connectedAndroidTest` | Instrumented test | `flutter test integration_test/` |
| `./gradlew lint` | Static analysis | `dart analyze` |
| `./gradlew build` | Full build | `flutter build` |
| `./gradlew :feature:home:test` | Tek modül test | - |
| `./gradlew dependencies` | Dependency tree | `flutter pub deps` |

### Debug Komutları

```bash
# Dependency çakışmalarını gör
./gradlew :app:dependencies --configuration releaseRuntimeClasspath

# Build cache'i zorla temizle
./gradlew clean build --no-build-cache

# Parallel build'i kapat (hata ayıklama için)
./gradlew build --no-parallel
```

---

## 15. Yeni Feature Ekleme Adımları

### Senaryo: "Profile" Feature'ı Ekleme (Feature-First Yapı)

#### Adım 1: Feature-First Klasör Yapısını Oluştur

```bash
# Feature-first yapıyla tüm katmanları oluştur
mkdir -p feature/profile/src/main/kotlin/com/example/myapplication/feature/profile/{data/{datasource,di,mapper,model,repository},domain/{model,repository,usecase},presentation/{profile,navigation}}
```

#### Adım 2: settings.gradle.kts'e Ekle

```kotlin
// settings.gradle.kts
include(":feature:profile")
```

#### Adım 3: build.gradle.kts Oluştur

```kotlin
// feature/profile/build.gradle.kts
plugins {
    id("myapp.android.feature")
}

android {
    namespace = "com.example.myapplication.feature.profile"
}

dependencies {
    // Feature-specific dependencies
}
```

#### Adım 4: AndroidManifest.xml Oluştur

```xml
<!-- feature/profile/src/main/AndroidManifest.xml -->
<?xml version="1.0" encoding="utf-8"?>
<manifest />
```

#### Adım 5: Navigation Dosyası

```kotlin
// feature/profile/presentation/navigation/ProfileNavigation.kt
package com.example.myapplication.feature.profile.presentation.navigation

import com.example.myapplication.feature.profile.presentation.profile.ProfileRoute

const val PROFILE_ROUTE = "profile"

fun NavController.navigateToProfile(navOptions: NavOptions? = null) {
    navigate(PROFILE_ROUTE, navOptions)
}

fun NavGraphBuilder.profileScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
) {
    composable(route = PROFILE_ROUTE) {
        ProfileRoute(
            onNavigateBack = onNavigateBack,
            onNavigateToEditProfile = onNavigateToEditProfile,
        )
    }
}
```

#### Adım 6: Domain Layer Oluştur

```kotlin
// feature/profile/domain/model/ProfileModels.kt
data class ProfileData(
    val userId: String,
    val name: String,
    val email: String,
    val avatarUrl: String?,
)

// feature/profile/domain/repository/ProfileRepository.kt
interface ProfileRepository {
    fun getProfile(): Flow<Result<ProfileData>>
    suspend fun updateProfile(data: ProfileData): Result<ProfileData>
}

// feature/profile/domain/usecase/GetProfileUseCase.kt
class GetProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
    @Dispatcher(AppDispatchers.IO) dispatcher: CoroutineDispatcher,
) : NoParamFlowUseCase<ProfileData>(dispatcher) {
    override fun execute(): Flow<Result<ProfileData>> {
        return profileRepository.getProfile()
    }
}
```

#### Adım 7: Data Layer Oluştur

```kotlin
// feature/profile/data/repository/ProfileRepositoryImpl.kt
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val localDataSource: ProfileLocalDataSource,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) : ProfileRepository {
    override fun getProfile(): Flow<Result<ProfileData>> {
        return localDataSource.getProfile()
            .map { Result.Success(it.toDomain()) as Result<ProfileData> }
            .catch { emit(Result.Error(AppException.Local.DatabaseError(cause = it))) }
            .flowOn(dispatcher)
    }

    override suspend fun updateProfile(data: ProfileData): Result<ProfileData> {
        // Implementation
    }
}

// feature/profile/data/di/ProfileDataModule.kt
@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileDataModule {
    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository
}
```

#### Adım 8: ViewModel Oluştur

```kotlin
// feature/profile/presentation/profile/ProfileViewModel.kt
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
) : BaseViewModel<ProfileUiState, ProfileEvent>() {

    override fun initialState() = ProfileUiState()

    init {
        loadProfile()
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.Refresh -> loadProfile()
            is ProfileAction.EditProfile -> sendEvent(ProfileEvent.NavigateToEdit)
            is ProfileAction.Logout -> logout()
        }
    }

    private fun loadProfile() {
        getProfileUseCase()
            .onEach { result ->
                when (result) {
                    is Result.Success -> updateState { copy(profile = result.data, isLoading = false) }
                    is Result.Error -> updateState { copy(error = result.exception, isLoading = false) }
                    is Result.Loading -> updateState { copy(isLoading = true) }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun logout() {
        // Logout logic
        sendEvent(ProfileEvent.NavigateToLogin)
    }
}

data class ProfileUiState(
    val profile: ProfileData? = null,
    val isLoading: Boolean = false,
    val error: AppException? = null,
) : UiState

sealed interface ProfileEvent : UiEvent {
    data object NavigateToEdit : ProfileEvent
    data object NavigateToLogin : ProfileEvent
}

sealed interface ProfileAction {
    data object Refresh : ProfileAction
    data object EditProfile : ProfileAction
    data object Logout : ProfileAction
}
```

#### Adım 7: Screen Composable

```kotlin
// feature/profile/screen/ProfileScreen.kt
@Composable
fun ProfileRoute(
    onNavigateBack: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    viewModel.events.collectAsEffect { event ->
        when (event) {
            is ProfileEvent.NavigateToEdit -> onNavigateToEditProfile()
            is ProfileEvent.NavigateToLogin -> { /* Handle logout navigation */ }
        }
    }

    ProfileScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(
    uiState: ProfileUiState,
    onAction: (ProfileAction) -> Unit,
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopAppBar(
                title = "Profile",
                navigationIcon = AppIcons.ArrowBack,
                onNavigationClick = onNavigateBack,
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> AppFullScreenLoading()
            uiState.error != null -> ErrorContent(
                exception = uiState.error,
                onRetry = { onAction(ProfileAction.Refresh) }
            )
            uiState.user != null -> ProfileContent(
                user = uiState.user,
                onEditClick = { onAction(ProfileAction.EditProfile) },
                onLogoutClick = { onAction(ProfileAction.Logout) },
                modifier = Modifier.padding(paddingValues),
            )
        }
    }
}

@Composable
private fun ProfileContent(
    user: User,
    onEditClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppTheme.spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppAvatarImage(
            imageUrl = user.avatarUrl,
            contentDescription = user.name,
            size = 120.dp,
        )

        Spacer(modifier = Modifier.height(AppTheme.spacing.medium))

        Text(
            text = user.displayName,
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(AppTheme.spacing.large))

        AppButton(
            text = "Edit Profile",
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(AppTheme.spacing.small))

        AppOutlinedButton(
            text = "Logout",
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
```

#### Adım 8: app Modülüne Ekle

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":feature:profile"))
}
```

#### Adım 9: Navigation'a Kaydet

```kotlin
// app/navigation/AppNavHost.kt
NavHost(...) {
    // Mevcut route'lar...

    profileScreen(
        onNavigateBack = { navController.popBackStack() },
        onNavigateToEditProfile = { navController.navigate("edit_profile") },
    )
}
```

#### Adım 10: Sync ve Test

```bash
./gradlew :feature:profile:build
```

---

## Özet

Bu dokümantasyonla öğrendiğin temel konseptler:

1. **Gradle Build System** - pubspec.yaml'ın daha güçlü versiyonu
2. **Convention Plugins** - DRY prensibiyle build konfigürasyonu
3. **Multi-Module Architecture** - Ölçeklenebilir proje yapısı
4. **Hilt DI** - get_it'in Android versiyonu (compile-time safe)
5. **Jetpack Compose** - Flutter widgets'ın Android karşılığı
6. **ViewModel + StateFlow** - BLoC pattern'ın Android versiyonu
7. **Compose Navigation** - go_router benzeri type-safe navigation
8. **Retrofit** - Dio'nun Android karşılığı
9. **Room** - Drift/Hive'ın Android karşılığı
10. **Clean Architecture** - Katmanlı mimari

Flutter'daki deneyimin Android'e taşınması artık çok daha kolay olacak!
