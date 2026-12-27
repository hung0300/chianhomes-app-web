package com.example.model

import androidx.annotation.DrawableRes

enum class BranchId(val label: String, val shortLabel: String) {
    CHIAN_1("Chian 1 • Homestay Hoa Lư", "Chian 1 Hoa Lư"),
    CHIAN_2("Chian 2 • Mua Cave & Dorm", "Chian 2 Hang Múa"),
    CHIAN_HOTEL("Chian Hotel • 75 Trịnh Tú", "Chian Hotel"),
}

enum class GalleryBranchFilter(val label: String) {
    ALL("Cả 2 cơ sở"),
    CHIAN_1("Chian 1 Hoa Lư"),
    CHIAN_2("Chian 2 Hang Múa"),
    CHIAN_HOTEL("Chian Hotel"),
}

enum class GalleryAlbum(
    val label: String,
    val branchId: BranchId,
) {
    EXTERIOR_DAY("Ngoại thất ngày", BranchId.CHIAN_1),
    EXTERIOR_NIGHT("Ngoại thất đêm", BranchId.CHIAN_1),
    ROOM_A("Phòng A Class", BranchId.CHIAN_1),
    ROOM_FAMILY("Phòng Family", BranchId.CHIAN_1),
    ROOM_B("Phòng B Class", BranchId.CHIAN_1),
    ROOM_C1("Phòng C1 Panorama", BranchId.CHIAN_1),
    ROOM_C("Phòng C Class", BranchId.CHIAN_1),
    CHIAN_2_NATURE("Chian 2 Hang Múa", BranchId.CHIAN_2),
}

enum class RoomFilterBranch(val label: String) {
    ALL("Tất cả cơ sở"),
    CHIAN_1("Chian 1 Hoa Lư"),
    CHIAN_2("Chian 2 Hang Múa"),
    FAVORITES("Đã yêu thích"),
}

enum class CapacityFilter(val label: String, val minGuests: Int) {
    ANY("Mọi số khách", 1),
    COUPLE("2 khách", 2),
    FAMILY("3–4 khách", 3),
}

data class GalleryPhoto(
    val id: String,
    val title: String,
    val tag: String,
    @DrawableRes val imageRes: Int,
    val branchId: BranchId = BranchId.CHIAN_1,
    val album: GalleryAlbum = GalleryAlbum.EXTERIOR_DAY,
    val aspectRatio: Float = 1.33f,
)

data class PropertyBranch(
    val id: BranchId,
    val name: String,
    val subtitle: String,
    val address: String,
    val geoUri: String,
    val highlights: List<String>,
    val checkInTime: String,
    val checkOutTime: String,
    val distanceNote: String,
    @DrawableRes val imageRes: Int,
    val isComingSoon: Boolean = false,
)

data class RoomType(
    val id: String,
    val branchId: BranchId,
    val name: String,
    val subtitle: String,
    val areaSqm: Int,
    val maxGuests: Int,
    val bedSummary: String,
    val viewType: String,
    val pricePerNightVnd: Long,
    val originalPricePerNightVnd: Long? = null,
    val roomCount: Int = 1,
    val hasBathtub: Boolean,
    val hasBalcony: Boolean,
    val description: String,
    val amenities: List<String>,
    @DrawableRes val imageRes: Int,
    val galleryImages: List<Int> = listOf(imageRes),
    val badge: String? = null,
)

data class NearbyAttraction(
    val id: String,
    val name: String,
    val distanceKm: String,
    val travelTime: String,
    val transportHint: String,
    val summary: String,
)

data class AddOnService(
    val id: String,
    val title: String,
    val description: String,
    val priceVnd: Long,
    val unitLabel: String,
)

data class BookingRecord(
    val code: String,
    val roomId: String,
    val roomName: String,
    val branchName: String,
    val checkInLabel: String,
    val checkOutLabel: String,
    val nights: Int,
    val adults: Int,
    val children: Int,
    val guestName: String,
    val guestPhone: String,
    val guestEmail: String,
    val selectedAddOnNames: List<String>,
    val specialRequest: String,
    val totalVnd: Long,
    val createdTimestamp: Long,
)

data class PolicyFaq(
    val id: String,
    val question: String,
    val answer: String,
)

sealed interface WebsiteCheckState {
    data object Idle : WebsiteCheckState
    data object Checking : WebsiteCheckState
    data class Reachable(val statusCode: Int, val finalUrl: String) : WebsiteCheckState
    data class Unreachable(val reason: String) : WebsiteCheckState
}
