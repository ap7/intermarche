package com.intermarche.moninter.domain.store

class NoStoreSelectedException : Exception("No store found")
class NotECommerceStoreException : Exception("This store is not an ECommerce store")