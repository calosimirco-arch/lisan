package it.lisan.app

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

// Client ID OAuth di tipo "Web" (client_type 3) dal file google-services.json: non è un segreto.
const val GOOGLE_WEB_CLIENT_ID = "516371360382-f5u41rqv4t7b4gucvrcjj8tispnq0tlp.apps.googleusercontent.com"

object LisanAuth {
    fun currentUser(): FirebaseUser? = FirebaseAuth.getInstance().currentUser

    suspend fun signIn(context: Context): FirebaseUser {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(GOOGLE_WEB_CLIENT_ID)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = CredentialManager.create(context).getCredential(context, request)
        val credential = result.credential
        require(credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) { "Credenziale Google non valida" }
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        return FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await().user
            ?: error("Utente non disponibile")
    }

    fun signOut() = FirebaseAuth.getInstance().signOut()
}
