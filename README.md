# MaterialAlertDialog

[![](https://jitpack.io/v/leodan11/MaterialAlertDialog.svg)](https://jitpack.io/#leodan11/MaterialAlertDialog)
[![API](https://img.shields.io/badge/API-23%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=23)

A fluent and extensible dialog API for Kotlin and Android.

> Version 2.0.0 is a breaking release. See the
> [migration guide](MIGRATION_GUIDE.md) before upgrading from v1.x.


## Installation

#### Gradle

- Step 1. Add the JitPack repository to your build file. Add it in your root build.gradle at the end of repositories:

```gradle
allprojects {
  repositories {
      maven { url 'https://jitpack.io' }
      }
  }
```

- Step 2. Add the dependency

```gradle
dependencies {
    implementation 'com.github.leodan11:MaterialAlertDialog:{latest_version}'
}
```

#### Kotlin

- Step 1. Add the JitPack repository to your build file. Add it in your root build.gradle at the end of repositories:

```kotlin
repositories {
  maven(url = "https://jitpack.io")
}
```

- Step 2. Add the dependency

```kotlin
dependencies {
  implementation("com.github.leodan11:MaterialAlertDialog:${latest_version}")
}
```

#### Maven

- Step 1. Add the JitPack repository

```xml
  <repositories>
    <repository>
      <id>jitpack.io</id>
      <url>https://jitpack.io</url>
    </repository>
  </repositories>
```

- Step 2. Add the dependency

```xml
  <dependency>
    <groupId>com.github.leodan11</groupId>
      <artifactId>MaterialAlertDialog</artifactId>
      <version>latest_version</version>
   </dependency>
```

## Documentation

A beautiful, fluid, and extensible dialogs API for Kotlin & Android.
See the [documentation](https://github.com/leodan11/MaterialAlertDialog/wiki) for examples and general usage of this library.
The wiki is the canonical reference for dialog-specific examples; this README
only covers installation and release-level guidance.

### New in 2.1.0

Show an HTTP error from a `Context` or `Fragment`. Your app supplies the
response and decides when to retry. HTML pages retain their styles in a large
dialog with zoom, scrolling and fixed actions. JSON, plain text and empty
responses use the compact native dialog.

```kotlin
import com.github.leodan11.alertdialog.io.content.serverErrorAlertDialog
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload

serverErrorAlertDialog {
    setPayload(
        ServerErrorPayload.from(
            statusCode = 503,
            contentType = "text/html; charset=utf-8",
            body = """<style>h1 { color: #b3261e }</style><h1>Scheduled maintenance</h1>"""
        )
    )
    setPositiveButton("Retry") { dialog, _ ->
        dialog.dismiss()
        // Retry the request in your app.
    }
}.show()
```

Rendering is offline by default. To resolve relative stylesheets and images,
pass a trusted `baseUrl = "https://example.org/errors/"` to `from`. Only HTTPS
resources on the same host and port are allowed. The host app must declare
`android.permission.INTERNET`; without it, only embedded resources are shown.
The library adds no permissions. JavaScript, navigation, form submissions
and local file access are disabled.

`payload.html` holds the original HTML up to 524,288 characters. Larger pages
and devices without a working WebView use `payload.body`, a plain-text preview
of up to 16,384 characters. The demo includes a maintenance page and a wide
diagnostic page with synthetic data.

> [!WARNING]
> Only display responses intended for end users. The dialog does not redact
> sensitive information. Never expose `YII_DEBUG` pages, server paths, source
> code or stack traces in production.

Add HTTPS links to the About dialog:

```kotlin
AboutAlertDialog.Builder(context)
    .addLink("Source code", "https://github.com/leodan11/MaterialAlertDialog")
    .setPositiveButton { dialog, _ -> dialog.dismiss() }
    .create()
    .show()
```

### Runtime font changes

Every built-in dialog can update its typography after creation, including while
it is visible. The theme's `materialDialogFontStyle` remains the default.

```kotlin
val dialog = MaterialAlertDialogInput.Builder(context)
    .setInputHint("Name")
    .create()

dialog.show()
dialog.setFontStyle(FontStyle.ROBOTO)
dialog.setCustomFont(R.font.my_font)
dialog.clearFontStyleOverride()
```

License
-------

    MIT License
    
    Copyright (c) 2022 Leonardo D. Palma
    
    Permission is hereby granted, free of charge, to any person obtaining a copy
    of this software and associated documentation files (the "Software"), to deal
    in the Software without restriction, including without limitation the rights
    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
    copies of the Software, and to permit persons to whom the Software is
    furnished to do so, subject to the following conditions:
    
    The above copyright notice and this permission notice shall be included in all
    copies or substantial portions of the Software.
    
    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
    SOFTWARE.
