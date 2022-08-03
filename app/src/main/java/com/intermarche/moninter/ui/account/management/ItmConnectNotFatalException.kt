package com.intermarche.moninter.ui.account.management

class ItmConnectConfigException(throwable: Throwable) : Exception(throwable)
class ItmConnectAuthenticationException(throwable: Throwable?) : Exception(throwable)
class ItmConnectFetchTokenAfterLoginException(throwable: Throwable?) : Exception(throwable)
class FetchAccountFailAfterLogin(throwable: Throwable) : Exception(throwable)
