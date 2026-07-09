package com.grace.campusmarketplace.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.grace.campusmarketplace.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val profile: UserProfile) : ProfileState()
    data class Error(val message: String) : ProfileState()
    object UpdateSuccess : ProfileState()
}

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val profileState: StateFlow<ProfileState> = _profileState

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    init {
        fetchCurrentProfile()
    }

    fun fetchCurrentProfile() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                val doc = db.collection("users").document(uid).get().await()
                val profile = doc.toObject(UserProfile::class.java)
                _userProfile.value = profile
                if (profile != null) {
                    _profileState.value = ProfileState.Success(profile)
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Failed to load profile")
            }
        }
    }

    fun updateProfile(
        fullName: String,
        phoneNumber: String,
        imageUri: Uri?
    ) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            try {
                var imageUrl = _userProfile.value?.profileImageUrl ?: ""
                
                if (imageUri != null) {
                    val storageRef = storage.reference.child("profiles/$uid")
                    storageRef.putFile(imageUri).await()
                    imageUrl = storageRef.downloadUrl.await().toString()
                }

                val updates = mapOf(
                    "fullname" to fullName,
                    "phoneNumber" to phoneNumber,
                    "profileImageUrl" to imageUrl
                )

                db.collection("users").document(uid).update(updates).await()
                
                // Refresh local data
                fetchCurrentProfile()
                _profileState.value = ProfileState.UpdateSuccess
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Update failed")
            }
        }
    }
}
