package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper

class ValidationErrorMapper(val gson: Gson) : ErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return if (throwable is BadRequestException) {
            getError(throwable)
        } else {
            throwable
        }
    }

    private fun getError(throwable: BadRequestException): Throwable {
        val errorObject = gson.fromJson(throwable.errorBody, ErrorJson::class.java).errors?.firstOrNull()
        return when (errorObject?.code) {
            //Erreur technique + retour panier
            "BAD_REQUEST" -> {
                // already a bad request exception
                throwable
            }
            //Erreur technique + retour panier
            "UNKNOWN_PAYLINE_TOKEN" -> {
                UnknownPaylineTokenException(throwable)
            }
            //Erreur spécifique "Paiement refusé" + retour panier
            "PAYLINE_TRANSACTION_REFUSED" -> {
                PaylineTransactionRefusedException(throwable)
            }
            //Erreur technique + retour panier
            "ORDER_ALREADY_CREATED" -> {
                OrderAlreadyCreatedException(throwable)
            }
            else -> throwable
        }
    }

}

class UnknownPaylineTokenException(throwable: Throwable) : Exception(throwable)
class PaylineTransactionRefusedException(throwable: Throwable) : Exception(throwable)
class OrderAlreadyCreatedException(throwable: Throwable) : Exception(throwable)