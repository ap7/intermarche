package com.intermarche.moninter.domain.store

class NoStoreException : Exception("No store found")
class NotECommerceStoreException : Exception("This store is not an ECommerce store")