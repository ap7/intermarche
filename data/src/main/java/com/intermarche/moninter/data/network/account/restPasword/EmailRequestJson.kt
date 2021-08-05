package com.intermarche.moninter.data.network.account.restPasword

import com.google.gson.annotations.SerializedName

data class EmailRequestJson(@SerializedName("email") val email: String)