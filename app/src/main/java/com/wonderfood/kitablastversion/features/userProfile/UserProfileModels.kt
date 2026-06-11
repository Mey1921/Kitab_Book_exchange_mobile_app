package com.wonderfood.kitablastversion.features.userProfile

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class UserProfile(
    val id: String = "",
    val email: String = "",
    
    @get:PropertyName("username")
    @set:PropertyName("username")
    var displayName: String = "",
    
    val bio: String = "",
    
    @get:PropertyName("profileImgUrl")
    @set:PropertyName("profileImgUrl")
    var profileImageUrl: String = "",
    
    val address: String = "", // formatted address
    
    @get:PropertyName("createdAt")
    val memberSince: Timestamp = Timestamp.now()
)
