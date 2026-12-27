package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ChianCatalog
import com.example.data.ChianGalleryData
import com.example.data.ChianPreferencesRepository
import com.example.data.LocalizedContent
import com.example.data.WebsiteStatusChecker
import com.example.model.AddOnService
import com.example.model.BookingRecord
import com.example.model.BranchId
import com.example.model.CapacityFilter
import com.example.model.GalleryAlbum
import com.example.model.GalleryBranchFilter
import com.example.model.GalleryPhoto
import com.example.model.NearbyAttraction
import com.example.model.PolicyFaq
import com.example.model.PropertyBranch
import com.example.model.RoomFilterBranch
import com.example.model.RoomType
import com.example.model.WebsiteCheckState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class BookingDraftState(
    val selectedRoomId: String = ChianCatalog.rooms.first().id,
    val checkInMillis: Long = defaultCheckInMillis(),
    val nights: Int = 2,
    val adults: Int = 2,
    val children: Int = 0,
    val selectedAddOnIds: Set<String> = emptySet(),
    val guestName: String = "",
    val guestPhone: String = "",
    val guestEmail: String = "",
    val specialRequest: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val latestConfirmedBooking: BookingRecord? = null,
) {
    val checkOutMillis: Long
        get() = checkInMillis + nights * MILLIS_PER_DAY

    val checkInFormatted: String
        get() = formatDate(checkInMillis)

    val checkOutFormatted: String
        get() = formatDate(checkOutMillis)

    companion object {
        private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L

        fun defaultCheckInMillis(): Long {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 14)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.timeInMillis
        }

        fun formatDate(millis: Long): String {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
            return sdf.format(millis)
        }
    }
}

data class ChianUiState(
    val language: AppLanguage = AppLanguage.VI,
    val isDarkModeOverride: Boolean? = null,
    val branches: List<PropertyBranch> = ChianCatalog.branches,
    val allRooms: List<RoomType> = ChianCatalog.rooms,
    val filteredRooms: List<RoomType> = ChianCatalog.rooms,
    val favoriteRoomIds: Set<String> = emptySet(),
    val branchFilter: RoomFilterBranch = RoomFilterBranch.ALL,
    val capacityFilter: CapacityFilter = CapacityFilter.ANY,
    val showCompareTable: Boolean = false,
    val websiteGallery: List<GalleryPhoto> = ChianCatalog.websiteGallery,
    val allGalleryPhotos: List<GalleryPhoto> = ChianGalleryData.allPhotos,
    val galleryBranchFilter: GalleryBranchFilter = GalleryBranchFilter.ALL,
    val galleryAlbumFilter: GalleryAlbum? = null,
    val filteredGalleryPhotos: List<GalleryPhoto> = ChianGalleryData.allPhotos,
    val attractions: List<NearbyAttraction> = ChianCatalog.attractions,
    val addOnServices: List<AddOnService> = ChianCatalog.addOnServices,
    val policies: List<PolicyFaq> = ChianCatalog.policies,
    val bookingDraft: BookingDraftState = BookingDraftState(),
    val bookingTabIndex: Int = 0, // 0 = Chian Homestay, 1 = Chian Hotel
    val savedBookings: List<BookingRecord> = emptyList(),
    val heritageStamps: Map<String, String> = emptyMap(),
    val websiteCheckState: WebsiteCheckState = WebsiteCheckState.Idle,
) {
    val l10n: LocalizedContent
        get() = LocalizedContent(language)

    val selectedRoom: RoomType
        get() = allRooms.firstOrNull { it.id == bookingDraft.selectedRoomId } ?: allRooms.first()

    val roomSubtotalVnd: Long
        get() = selectedRoom.pricePerNightVnd * bookingDraft.nights

    val addOnsTotalVnd: Long
        get() = addOnServices.filter { it.id in bookingDraft.selectedAddOnIds }.sumOf { service ->
            when (service.id) {
                "motorbike" -> service.priceVnd * bookingDraft.nights
                "tour_trangan" -> service.priceVnd * (bookingDraft.adults + bookingDraft.children).coerceAtLeast(1)
                else -> service.priceVnd
            }
        }

    val bookingGrandTotalVnd: Long
        get() = roomSubtotalVnd + addOnsTotalVnd
}

private data class LocalFilterState(
    val branchFilter: RoomFilterBranch = RoomFilterBranch.ALL,
    val capacityFilter: CapacityFilter = CapacityFilter.ANY,
    val showCompareTable: Boolean = false,
    val galleryBranchFilter: GalleryBranchFilter = GalleryBranchFilter.ALL,
    val galleryAlbumFilter: GalleryAlbum? = null,
    val bookingDraft: BookingDraftState = BookingDraftState(),
    val bookingTabIndex: Int = 0,
    val websiteCheckState: WebsiteCheckState = WebsiteCheckState.Idle,
)

class ChianViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChianPreferencesRepository(application.applicationContext)
    private val localState = MutableStateFlow(LocalFilterState())

    private val prefsHeaderFlow = combine(
        repository.appLanguage,
        repository.isDarkMode,
        repository.heritageStamps,
    ) { lang, darkModeOverride, stamps ->
        Triple(lang, darkModeOverride, stamps)
    }

    val uiState: StateFlow<ChianUiState> = combine(
        localState,
        repository.favoriteRoomIds,
        repository.savedBookings,
        prefsHeaderFlow,
    ) { local, favorites, bookings, prefsTriple ->
        val (lang, darkModeOverride, stamps) = prefsTriple
        val filteredRooms = ChianCatalog.rooms.filter { room ->
            val branchMatches = when (local.branchFilter) {
                RoomFilterBranch.ALL -> true
                RoomFilterBranch.CHIAN_1 -> room.branchId == BranchId.CHIAN_1
                RoomFilterBranch.CHIAN_2 -> room.branchId == BranchId.CHIAN_2
                RoomFilterBranch.FAVORITES -> room.id in favorites
            }
            val capacityMatches = when (local.capacityFilter) {
                CapacityFilter.ANY -> true
                CapacityFilter.COUPLE -> room.maxGuests >= 2
                CapacityFilter.FAMILY -> room.maxGuests >= 3
            }
            branchMatches && capacityMatches
        }

        val filteredPhotos = ChianGalleryData.allPhotos.filter { photo ->
            val branchMatches = when (local.galleryBranchFilter) {
                GalleryBranchFilter.ALL -> true
                GalleryBranchFilter.CHIAN_1 -> photo.branchId == BranchId.CHIAN_1
                GalleryBranchFilter.CHIAN_2 -> photo.branchId == BranchId.CHIAN_2
                GalleryBranchFilter.CHIAN_HOTEL -> photo.branchId == BranchId.CHIAN_HOTEL
            }
            val albumMatches = local.galleryAlbumFilter == null || photo.album == local.galleryAlbumFilter
            branchMatches && albumMatches
        }

        ChianUiState(
            language = lang,
            isDarkModeOverride = darkModeOverride,
            filteredRooms = filteredRooms,
            favoriteRoomIds = favorites,
            branchFilter = local.branchFilter,
            capacityFilter = local.capacityFilter,
            showCompareTable = local.showCompareTable,
            galleryBranchFilter = local.galleryBranchFilter,
            galleryAlbumFilter = local.galleryAlbumFilter,
            filteredGalleryPhotos = filteredPhotos,
            bookingDraft = local.bookingDraft,
            bookingTabIndex = local.bookingTabIndex,
            savedBookings = bookings,
            heritageStamps = stamps,
            websiteCheckState = local.websiteCheckState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChianUiState(),
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun toggleLanguage() {
        val next = if (uiState.value.language == AppLanguage.VI) AppLanguage.EN else AppLanguage.VI
        setLanguage(next)
    }

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(!currentlyDark)
        }
    }

    fun toggleHeritageStamp(siteId: String) {
        val dateLabel = BookingDraftState.formatDate(System.currentTimeMillis())
        viewModelScope.launch {
            repository.toggleHeritageStamp(siteId, dateLabel)
        }
    }

    fun setBranchFilter(filter: RoomFilterBranch) {
        localState.update { it.copy(branchFilter = filter) }
    }

    fun setCapacityFilter(filter: CapacityFilter) {
        localState.update { it.copy(capacityFilter = filter) }
    }

    fun toggleCompareTable() {
        localState.update { it.copy(showCompareTable = !it.showCompareTable) }
    }

    fun toggleFavoriteRoom(roomId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteRoom(roomId)
        }
    }

    fun setGalleryBranchFilter(filter: GalleryBranchFilter) {
        localState.update { state ->
            val resetAlbum = state.galleryAlbumFilter?.let { album ->
                when (filter) {
                    GalleryBranchFilter.ALL -> album
                    GalleryBranchFilter.CHIAN_1 -> album.takeIf { it.branchId == BranchId.CHIAN_1 }
                    GalleryBranchFilter.CHIAN_2 -> album.takeIf { it.branchId == BranchId.CHIAN_2 }
                    GalleryBranchFilter.CHIAN_HOTEL -> null
                }
            }
            state.copy(
                galleryBranchFilter = filter,
                galleryAlbumFilter = if (filter == GalleryBranchFilter.CHIAN_2) {
                    GalleryAlbum.CHIAN_2_NATURE
                } else {
                    resetAlbum
                },
            )
        }
    }

    fun setGalleryAlbumFilter(album: GalleryAlbum?) {
        localState.update { it.copy(galleryAlbumFilter = album) }
    }

    fun setBookingTabIndex(index: Int) {
        localState.update { it.copy(bookingTabIndex = index.coerceIn(0, 1)) }
    }

    fun selectRoomForBooking(roomId: String) {
        localState.update { state ->
            val targetTab = if (roomId.contains("hotel", ignoreCase = true)) 1 else 0
            state.copy(
                bookingTabIndex = targetTab,
                bookingDraft = state.bookingDraft.copy(
                    selectedRoomId = roomId,
                    latestConfirmedBooking = null,
                ),
            )
        }
    }

    fun updateQuickSearch(branchFilter: RoomFilterBranch, nights: Int, adults: Int) {
        localState.update { state ->
            state.copy(
                branchFilter = branchFilter,
                bookingDraft = state.bookingDraft.copy(
                    nights = nights.coerceIn(1, 14),
                    adults = adults.coerceIn(1, 6),
                ),
            )
        }
    }

    fun updateCheckInDate(millis: Long) {
        localState.update { state ->
            state.copy(
                bookingDraft = state.bookingDraft.copy(
                    checkInMillis = millis,
                    latestConfirmedBooking = null,
                ),
            )
        }
    }

    fun updateNights(delta: Int) {
        localState.update { state ->
            val next = (state.bookingDraft.nights + delta).coerceIn(1, 14)
            state.copy(bookingDraft = state.bookingDraft.copy(nights = next, latestConfirmedBooking = null))
        }
    }

    fun updateAdults(delta: Int) {
        localState.update { state ->
            val next = (state.bookingDraft.adults + delta).coerceIn(1, 6)
            state.copy(bookingDraft = state.bookingDraft.copy(adults = next, latestConfirmedBooking = null))
        }
    }

    fun updateChildren(delta: Int) {
        localState.update { state ->
            val next = (state.bookingDraft.children + delta).coerceIn(0, 4)
            state.copy(bookingDraft = state.bookingDraft.copy(children = next, latestConfirmedBooking = null))
        }
    }

    fun toggleAddOn(serviceId: String) {
        localState.update { state ->
            val current = state.bookingDraft.selectedAddOnIds
            val next = if (serviceId in current) current - serviceId else current + serviceId
            state.copy(bookingDraft = state.bookingDraft.copy(selectedAddOnIds = next, latestConfirmedBooking = null))
        }
    }

    fun updateGuestName(name: String) {
        localState.update { state ->
            state.copy(bookingDraft = state.bookingDraft.copy(guestName = name, nameError = null))
        }
    }

    fun updateGuestPhone(phone: String) {
        localState.update { state ->
            state.copy(bookingDraft = state.bookingDraft.copy(guestPhone = phone, phoneError = null))
        }
    }

    fun updateGuestEmail(email: String) {
        localState.update { state ->
            state.copy(bookingDraft = state.bookingDraft.copy(guestEmail = email))
        }
    }

    fun updateSpecialRequest(request: String) {
        localState.update { state ->
            state.copy(bookingDraft = state.bookingDraft.copy(specialRequest = request))
        }
    }

    fun submitBooking() {
        val snapshot = uiState.value
        val draft = snapshot.bookingDraft
        val trimmedName = draft.guestName.trim()
        val trimmedPhone = draft.guestPhone.trim()

        val nameErr = if (trimmedName.length < 2) "Vui lòng nhập họ tên khách hàng." else null
        val digitsOnly = trimmedPhone.filter { it.isDigit() }
        val phoneErr = if (digitsOnly.length < 9) "Vui lòng nhập số điện thoại liên hệ hợp lệ." else null

        if (nameErr != null || phoneErr != null) {
            localState.update { state ->
                state.copy(bookingDraft = state.bookingDraft.copy(nameError = nameErr, phoneError = phoneErr))
            }
            return
        }

        val room = snapshot.selectedRoom
        val branch = ChianCatalog.branches.first { it.id == room.branchId }
        val addOnNames = snapshot.addOnServices
            .filter { it.id in draft.selectedAddOnIds }
            .map { it.title }
        val randomSuffix = (1000..9999).random()
        val record = BookingRecord(
            code = "CH-$randomSuffix",
            roomId = room.id,
            roomName = room.name,
            branchName = branch.name,
            checkInLabel = draft.checkInFormatted,
            checkOutLabel = draft.checkOutFormatted,
            nights = draft.nights,
            adults = draft.adults,
            children = draft.children,
            guestName = trimmedName,
            guestPhone = trimmedPhone,
            guestEmail = draft.guestEmail.trim(),
            selectedAddOnNames = addOnNames,
            specialRequest = draft.specialRequest.trim(),
            totalVnd = snapshot.bookingGrandTotalVnd,
            createdTimestamp = System.currentTimeMillis(),
        )

        viewModelScope.launch {
            repository.saveBooking(record)
            localState.update { state ->
                state.copy(
                    bookingDraft = state.bookingDraft.copy(
                        latestConfirmedBooking = record,
                        nameError = null,
                        phoneError = null,
                    ),
                )
            }
        }
    }

    fun dismissConfirmation() {
        localState.update { state ->
            state.copy(bookingDraft = state.bookingDraft.copy(latestConfirmedBooking = null))
        }
    }

    fun deleteBooking(code: String) {
        viewModelScope.launch {
            repository.deleteBooking(code)
        }
    }

    fun checkWebsiteStatus() {
        localState.update { it.copy(websiteCheckState = WebsiteCheckState.Checking) }
        viewModelScope.launch {
            val result = WebsiteStatusChecker.checkChianWebsite()
            localState.update { it.copy(websiteCheckState = result) }
        }
    }

    fun getRoomById(roomId: String): RoomType? = ChianCatalog.rooms.firstOrNull { it.id == roomId }
}
