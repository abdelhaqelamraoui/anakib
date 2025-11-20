# Anakib WebView App

Anakib is a simple, configurable Android application that serves as a dedicated WebView wrapper for a specific website. The app is built with modern Android development tools, including Kotlin and Jetpack Compose. It is designed to provide a seamless, browser-like experience for a single target URL, with features to ensure robustness and a good user experience.

## Features

-   **Configurable URL**: The website URL is loaded from a variable, intended to be replaced with a value from the app's settings.
-   **Full-Screen WebView**: The website is displayed in a full-screen `WebView` component.
-   **Mobile-First Experience**: The `WebView` identifies as a standard mobile browser to ensure websites serve their mobile-optimized versions.
-   **Back Button Navigation**: The physical back button correctly navigates through the `WebView`'s browsing history. If there is no history to go back to, the app exits.
-   **External Link Restriction**: A simple boolean flag (`allowExternalLinks`) can be set to `false` to prevent users from navigating to websites other than the configured one. Clicking an external link will reset the view to the initial URL.
-   **Custom Offline Screen**: If the internet connection is lost, a user-friendly, native-looking error screen is displayed instead of the default browser error.
-   **Interactive "Try Again"**: The offline screen includes a "Try Again" button that allows the user to easily reload the page once their connection is restored.
-   **Rich Web Experience**: JavaScript, DOM Storage, file access (for uploads), and other modern web features are enabled for maximum compatibility with today's websites.

## How It Works

The app consists of a single `MainActivity` that uses a Jetpack Compose `WebViewScreen` composable.

1.  **Initialization**: In `MainActivity`, a `urlToLoad` is defined. This is where you would integrate your settings logic (e.g., using `SharedPreferences`) to retrieve the user-defined URL.
2.  **WebView Setup**: The `WebViewScreen` composable creates a `WebView` instance with a comprehensive set of configurations:
    -   A custom `WebViewClient` is attached to intercept page loading events.
    -   A `JavascriptInterface` ("Android") is added to allow communication from the error page's JavaScript back to the Kotlin code.
    -   The `User-Agent` string is set to mimic a modern mobile Chrome browser, ensuring compatibility and proper mobile site rendering.
3.  **Error Handling**:
    -   The `onReceivedError` method in the `WebViewClient` detects when a page fails to load (e.g., due to no internet).
    -   It saves the failing URL and then loads a custom-styled HTML string into the `WebView`.
    -   This HTML includes an SVG icon and CSS to create a centered, material-style "card" that looks like a native component.
4.  **Retry Logic**:
    -   The "Try Again" button in the custom error page has an `onclick` attribute that calls `Android.retryLoad('URL')`, passing the saved failing URL.
    -   This triggers the `retryLoad` function in the `WebAppInterface` class, which then tells the `WebView` to attempt to load the original URL again.

## How to Build and Run

1.  Clone this repository.
2.  Open the project in Android Studio.
3.  Let Gradle sync the project dependencies.
4.  Build and run the app on an Android emulator or a physical device.

## Future Improvements

-   **Settings Screen**: Create a user interface where the user can input and save their desired website URL. This URL would then be saved using `SharedPreferences` and loaded in `MainActivity`.
-   **Pull-to-Refresh**: Implement a `SwipeRefreshLayout` to allow users to refresh the page by swiping down.
-   **Loading Indicator**: Show a progress bar or spinner while the `WebView` is loading a new page.
-   **Handling Permissions**: Add runtime permission requests for features like location or camera if the websites being loaded require them.
