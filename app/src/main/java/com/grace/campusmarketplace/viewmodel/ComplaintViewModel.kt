package com.grace.campusmarketplace.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.grace.campusmarketplace.model.Complaint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ComplaintState {
    object Idle : ComplaintState()
    object Loading : ComplaintState()
    data class Success(val message: String) : ComplaintState()
    data class Error(val message: String) : ComplaintState()
}

class ComplaintViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()

    private val _complaintState = MutableStateFlow<ComplaintState>(ComplaintState.Idle)
    val complaintState: StateFlow<ComplaintState> = _complaintState

    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    val complaints: StateFlow<List<Complaint>> = _complaints

    fun submitComplaint(complaint: Complaint) {
        viewModelScope.launch {
            _complaintState.value = ComplaintState.Loading
            try {
                val docRef = firestore.collection("complaints").document()
                val complaintWithId = complaint.copy(id = docRef.id)
                docRef.set(complaintWithId).await()
                _complaintState.value = ComplaintState.Success("Complaint submitted successfully. Admin will review it.")
            } catch (e: Exception) {
                _complaintState.value = ComplaintState.Error(e.localizedMessage ?: "Failed to submit complaint")
            }
        }
    }

    fun fetchAllComplaints() {
        viewModelScope.launch {
            _complaintState.value = ComplaintState.Loading
            try {
                firestore.collection("complaints")
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, e ->
                        if (e != null) {
                            _complaintState.value = ComplaintState.Error(e.localizedMessage ?: "Error listening to complaints")
                            return@addSnapshotListener
                        }
                        if (snapshot != null) {
                            val list = snapshot.toObjects(Complaint::class.java)
                            _complaints.value = list
                            _complaintState.value = ComplaintState.Idle
                        }
                    }
            } catch (e: Exception) {
                _complaintState.value = ComplaintState.Error(e.localizedMessage ?: "Failed to fetch complaints")
            }
        }
    }

    fun updateComplaintStatus(complaintId: String, status: String) {
        viewModelScope.launch {
            try {
                firestore.collection("complaints").document(complaintId)
                    .update("status", status).await()
            } catch (e: Exception) {
                _complaintState.value = ComplaintState.Error(e.localizedMessage ?: "Failed to update status")
            }
        }
    }

    fun resetState() {
        _complaintState.value = ComplaintState.Idle
    }
}
