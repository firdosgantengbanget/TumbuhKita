package com.tumbuhkita.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.tumbuhkita.app.data.model.User
import com.tumbuhkita.app.utils.Constants
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _loginResult = MutableLiveData<Result<Unit>>()
    val loginResult: LiveData<Result<Unit>> = _loginResult

    private val _registerResult = MutableLiveData<Result<Unit>>()
    val registerResult: LiveData<Result<Unit>> = _registerResult

    private val _resetResult = MutableLiveData<Result<Unit>>()
    val resetResult: LiveData<Result<Unit>> = _resetResult

    // ===================== LOGIN EMAIL =====================
    fun loginWithEmail(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _loginResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== LOGIN GOOGLE (FINAL FIX 🔥) =====================
    fun signInWithGoogle(idToken: String) {

        if (idToken.isEmpty()) {
            _loginResult.value = Result.failure(Exception("ID Token kosong"))
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                val firebaseUser = result.user ?: throw Exception("User null setelah login Google")

                val userRef = firestore
                    .collection(Constants.COLLECTION_USERS)
                    .document(firebaseUser.uid)

                val existingDoc = userRef.get().await()

                if (!existingDoc.exists()) {
                    // ✅ USER BARU
                    val userData = hashMapOf(
                        "uid"         to firebaseUser.uid,
                        "name"        to (firebaseUser.displayName ?: "Pengguna"),
                        "email"       to (firebaseUser.email ?: ""),
                        "phone"       to "",
                        "photoBase64" to ""
                    )
                    userRef.set(userData).await()

                } else {
                    // ✅ USER LAMA → JANGAN overwrite data penting
                    val updateMap = mutableMapOf<String, Any>()

                    val existingEmail = existingDoc.getString("email") ?: ""
                    val googleEmail   = firebaseUser.email ?: ""

                    if (googleEmail.isNotEmpty() && googleEmail != existingEmail) {
                        updateMap["email"] = googleEmail
                    }

                    if (updateMap.isNotEmpty()) {
                        userRef.update(updateMap).await()
                    }
                }

                _loginResult.value = Result.success(Unit)

            } catch (e: Exception) {
                e.printStackTrace()
                _loginResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== REGISTER =====================
    fun registerWithEmail(name: String, email: String, phone: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("UID tidak ditemukan")

                val user = User(
                    uid = uid,
                    name = name,
                    email = email,
                    phone = phone,
                    photoUrl = "" // optional, biar konsisten
                )

                firestore.collection(Constants.COLLECTION_USERS)
                    .document(uid)
                    .set(user)
                    .await()

                _registerResult.value = Result.success(Unit)

            } catch (e: Exception) {
                _registerResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== RESET PASSWORD =====================
    fun sendPasswordReset(email: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(email).await()
                _resetResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _resetResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ===================== SESSION =====================
    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun logout() = auth.signOut()
}