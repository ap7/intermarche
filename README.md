# Projet ITMRED - Android

# Project Setup

###  Prerequisites :

- Having  [Android Studio](https://developer.android.com/studio/install)  installed

### Installation
1.  Get the project source files
    ```
    git clone git@gitlab-ecommerce.intermarche.com:red/mobile/app-android-moninter.git
    ```
2.  Edit your local.properties file (in your project root dir) to disable dynatrace
    ```
    itm.dynatrace.enabled=false
    ```
3. Get the flutter submodule sources
    ```
   git submodule update --init --recursive
   ```
4. Download flutter version 2.2.3
    ```
5. With flutter sdk installed, init the flutter submodule
    ```
   # go to flutter submodule
   cd YOUR_PROJECT_DIR/flutter
   flutter pub get
   ```

### Code Style

For code style we are using [Ktlint](https://ktlint.github.io/) witch enhance code clarity and community conventions.
The integration of Ktlint is implemented through [gradle plugin](https://github.com/JLLeitschuh/ktlint-gradle)

* To activate Ktlint on your Android Studio execute the task:

```
./gradlew ktlintApplyToIdeaGlobally
```

* It is recommanded to add the format task as a git pre-commit hook

```
./gradlew addKtlintFormatGitPreCommitHook
```

To check source code format we can execute the task

```
./gradlew ktlintCheck
```

To try to format automatically all sources files we could execute the task

```
./gradlew ktlintFormat
```

### Static code analysis

We are using [Detekt]("https://detekt.github.io/detekt/") tool for static code analysis. 
Please install [Detekt Android Studio plugin]("https://plugins.jetbrains.com/plugin/10761-detekt") from plugin market place. 
From AS preferences, tools, detekt settings enable detekt plugin and make sure to add link to configuration file.(**_replace_with_your_project_path_**/config/detekt/detekt.yml)

> **Note**: To run static code analysis, you have to run the task
>```
>./gradlew detekt
>```

### Libraries

* [Kotlin](https://kotlinlang.org/)
* [RxJava](https://github.com/ReactiveX/RxJava)
* [Retrofit](https://square.github.io/retrofit/)
* [Dagger](https://google.github.io/dagger/)
* [Databinding](https://developer.android.com/topic/libraries/data-binding/)
* [Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)

## Running the tests
In order to run only "latest" flavor test, you can use this command to run tests
```
./gradlew clean testDebugUnitTest
```

### Project Structure
- app/
- appwidget/
- core/
- account/
- AccountViewModel
- cart/
- ShoppingCartViewModel
- search/
- SearchViewModel
- di/
- data/
- ShoppingCartRepositotyImpl
- local/
- account/
- cart/
- LocalShoppingCartRepository
- store/
- remote/
- account/
- cart/
- RemoteShoppingCartRepository
- store/
- domain/
- account/
- cart/
- ShoppingCartRepository
- ShoppingCart
- store/
- ext/
- glide/
- rx
- tools
- database/
- log/
- network/
- stats/
- ui/
- BaseActivity
- account/
- cart/
- home/
- search/
- store/
- shared/
- views/
- widgets/
- adapters/
- viewholders/
- util/
- util/

## Architecture (targeted as of january 2021)

App code is made of three main blocks:

* Domain, which includes data models and use cases
* Data, which includes way to communicate with _external_ interfaces (gate-
ways, db, ...)
* The app itself, which uses the two Domain and Data blocks and includes
directly views.

### Domain

The Domain module is where the definition of the business logic of the product
is lay. It has minimal dependencies.

One use-case prepares or computes the data for one specific business feature. They get and set data
 from external sources through the Data module. The view depends on the use-case to interact with
 the data.

### Data

This module is the interfaces between the use-cases and the various external interfaces of data. It
 implements various repositories. They implement the interfaces defined in the Domain module, and
  convert the data coming from external sources to the data models of the app.


### View

The view module uses a MVVM (Model View View-Model) architecture. Each screen has its view-model
 which get data from the appropriate use case, and prepare them to be automatically displayed in the
 layout using data binding.

### Developer cheatsheet to follow this architecture

* ViewModel uses UseCases - theys don't use Repositories.
* Usecase uses repositories: they don't use other usecases.
* Usecase provides observables interfaces using RX when asynchronicity is required.
