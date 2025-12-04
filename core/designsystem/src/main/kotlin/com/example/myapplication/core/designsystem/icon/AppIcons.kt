package com.example.myapplication.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star

/**
 * App Icons
 *
 * Centralized icon definitions for consistent usage across the app.
 * Using Material Icons - can be replaced with custom icons when provided by design team.
 */
object AppIcons {
    // Navigation
    val ArrowBack = Icons.AutoMirrored.Filled.ArrowBack
    val ArrowBackOutlined = Icons.AutoMirrored.Outlined.ArrowBack
    val Menu = Icons.Default.Menu
    val Close = Icons.Default.Close
    val ArrowRight = Icons.AutoMirrored.Filled.KeyboardArrowRight
    val MoreVert = Icons.Default.MoreVert

    // Actions
    val Add = Icons.Default.Add
    val Edit = Icons.Default.Edit
    val Delete = Icons.Default.Delete
    val Search = Icons.Default.Search
    val Share = Icons.Default.Share
    val Refresh = Icons.Default.Refresh
    val Check = Icons.Default.Check

    // Bottom Navigation
    val Home = Icons.Default.Home
    val HomeOutlined = Icons.Outlined.Home
    val Favorite = Icons.Default.Favorite
    val FavoriteOutlined = Icons.Outlined.FavoriteBorder
    val Person = Icons.Default.Person
    val PersonOutlined = Icons.Outlined.Person
    val Notifications = Icons.Default.Notifications
    val NotificationsOutlined = Icons.Outlined.Notifications
    val Settings = Icons.Default.Settings
    val SettingsOutlined = Icons.Outlined.Settings

    // Account
    val AccountCircle = Icons.Default.AccountCircle
    val AccountCircleOutlined = Icons.Outlined.AccountCircle
    val Email = Icons.Default.Email
    val Lock = Icons.Default.Lock
    val Logout = Icons.AutoMirrored.Filled.ExitToApp

    // Status
    val Info = Icons.Default.Info
    val Warning = Icons.Default.Warning
    val Star = Icons.Default.Star
    val StarOutlined = Icons.Outlined.Star
}
