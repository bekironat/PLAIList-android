package com.onat.plailist.model

 sealed class ViewState(val result: Any? = null, val error: Error? = null) {
     data class Initial(val message: String? = null) : ViewState()
     data class Loading(val message: String? = null) : ViewState()
     data class Success(val data: Any): ViewState(result = data)
     data class Failure(val reason: Error): ViewState(error = reason)
 }