# Projet ITMRED - Android

# Project Setup

###  Prerequisites :

- Having  [Android Studio](https://developer.android.com/studio/install)  installed

### Installation
1.  Get the project source files 
    ```
    git clone https://tools.publicis.sapient.com/bitbucket/scm/itmred/app-android-moninter.git
    ```
2.  Edit your local.properties file (in your project root dir) to disable dynatrace
    ```
    itm.dynatrace.enabled=false
    ```

###  Libraries
* [Kotlin](https://kotlinlang.org/)
* [RxJava](https://github.com/ReactiveX/RxJava)
* [Retrofit](https://square.github.io/retrofit/)
* [Dagger](https://google.github.io/dagger/)
* [Databinding](https://developer.android.com/topic/libraries/data-binding/)


## Running the tests
In order to run only "latest" flavor test, you can use this command to run tests 
```
./gradlew jenkinsTest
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



