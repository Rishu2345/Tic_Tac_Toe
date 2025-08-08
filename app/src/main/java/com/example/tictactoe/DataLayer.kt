package com.example.tictactoe

import androidx.room.Entity
import androidx.room.PrimaryKey

data class GoogleSignInResult(
    val userId: String?,
    val userName: String?,
    val userEmail: String?,
    val profilePicture: String?
)

data class UserGamingStatus(
    val uniqueId: String?,
    val userName: String?,
    val status:String?,
    val wins:Int?,
    val losses:Int?,
    val draw:Int?,
    val friendsList:List<String>?
)



@Entity(tableName = "gamingHistory")
data class UserGamesHistory(
    @PrimaryKey(autoGenerate = true)
    val id :Int = 0,
    val opponentName:String,
    val date:String,
    val result:String
)

data class FriendStatus(
    val name: String?,
    val userId: String?,
    val status: String
)

data class Score(
    val userName: String?,
    val wins:Int?
)

data class Theme(
    val backgroundImage:Int,
    val primaryColor: Long,
    val secondaryColor: Long,
)

object ThemeData {
    val themes = listOf(
        // Cloudy Themes
        Theme(R.drawable.cloudy1, 0xFF9090ACL, 0xFF484A82L),
        Theme(R.drawable.cloudy2, 0xFFAC736AL, 0xFFF6C8A4L),
        Theme(R.drawable.cloudy3, 0xFF5A8BABL, 0xFFAED5E4L),
        Theme(R.drawable.cloudy4, 0xFF91B4C6L, 0xFFCAD7DFL),

        // Sunny Themes
        Theme(R.drawable.sunny1, 0xFFFAE2BDL, 0xFFEFAA82L),
        Theme(R.drawable.sunny2, 0xFF9FDCA8L, 0xFF71A78FL),

        // Snowy Themes
        Theme(R.drawable.snowy1, 0xFF99B8CCL, 0xFFE4F1F9L),
        Theme(R.drawable.snowy2, 0xFFA7ACC4L, 0xFFE2E2E3L),

        // Rainy Themes
        Theme(R.drawable.rainy1, 0xFF40666AL, 0xFFC9E8E0L),
        Theme(R.drawable.rainy2, 0xFF7FC3AEL, 0xFFC9E8E0L),
        Theme(R.drawable.rainy3, 0xFF615273L, 0xFFC2B8FFL)
    )
}