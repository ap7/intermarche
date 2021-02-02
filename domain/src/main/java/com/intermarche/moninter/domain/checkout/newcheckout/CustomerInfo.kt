package com.intermarche.moninter.domain.checkout.newcheckout

data class CustomerInfo(val customerId: String,
                        val storeId: String,
                        val firstName: String?,
                        val lastName: String?,
                        val email: String?,
                        val civility: String?)