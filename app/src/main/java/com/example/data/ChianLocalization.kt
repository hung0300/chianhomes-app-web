package com.example.data

import com.example.model.AddOnService
import com.example.model.BranchId
import com.example.model.CapacityFilter
import com.example.model.GalleryAlbum
import com.example.model.GalleryBranchFilter
import com.example.model.GalleryPhoto
import com.example.model.PolicyFaq
import com.example.model.PropertyBranch
import com.example.model.RoomFilterBranch
import com.example.model.RoomType

enum class AppLanguage(val code: String, val label: String) {
    VI("vi", "VI"),
    EN("en", "EN"),
}

data class LocalizedContent(
    val language: AppLanguage,
) {
    val isEn: Boolean get() = language == AppLanguage.EN

    // Bottom Navigation
    val navHome: String get() = if (isEn) "Explore" else "Khám phá"
    val navRooms: String get() = if (isEn) "Rooms" else "Phòng"
    val navGallery: String get() = if (isEn) "Gallery" else "Ảnh"
    val navBooking: String get() = if (isEn) "Booking" else "Đặt phòng"
    val navHistory: String get() = if (isEn) "History" else "Sử Việt"
    val navContact: String get() = if (isEn) "Info" else "Liên hệ"

    // Home
    val locationBadge: String get() = if (isEn) "Hoa Lu • Ninh Binh" else "Hoa Lư • Ninh Bình"
    val heroSubtitle: String
        get() = if (isEn) {
            "A serene Mediterranean-inspired sanctuary with pools, breeze-block gardens & riverside cafe in Hoa Lu."
        } else {
            "Không gian nghỉ dưỡng mộc mạc tone nâu be, hồ bơi xanh mát & Cafe ven sông giữa lòng Hoa Lư."
        }
    val quickSearchTitle: String get() = if (isEn) "Quick room finder" else "Tra cứu phòng nhanh"
    val reviewsLabel: (Int) -> String
        get() = { count -> if (isEn) "$count reviews" else "$count đánh giá" }
    val branchAllShort: String get() = if (isEn) "All" else "Tất cả"
    val branch1Short: String get() = if (isEn) "Chian 1 Hoa Lu" else "Chian 1 Hoa Lư"
    val branch2Short: String get() = if (isEn) "Chian 2 Mua Cave" else "Chian 2 Hang Múa"
    val branchHotelShort: String get() = "Chian Hotel"
    val nightsLabel: String get() = if (isEn) "Nights" else "Số đêm lưu trú"
    val checkInOutHint: String
        get() = if (isEn) "Check-in 14:00 • Check-out 12:00" else "Nhận phòng 14:00 • Trả phòng 12:00"
    val nightValue: (Int) -> String
        get() = { n -> if (isEn) if (n == 1) "1 night" else "$n nights" else "$n đêm" }
    val guestsLabel: String get() = if (isEn) "Guests" else "Số khách"
    val guestsHint: String
        get() = if (isEn) "Best-matched room recommendations" else "Gợi ý hạng phòng phù hợp nhất"
    val guestValue: (Int) -> String
        get() = { n -> if (isEn) if (n == 1) "1 guest" else "$n guests" else "$n khách" }
    val viewMatchingRooms: String get() = if (isEn) "Find available rooms" else "Xem phòng phù hợp"
    val eyebrowBranches: String get() = if (isEn) "Our properties" else "Hệ thống cơ sở"
    val titleBranches: String get() = if (isEn) "Our stays in Ninh Binh" else "Hệ thống cơ sở tại Ninh Bình"
    val actionMapContact: String get() = if (isEn) "Map & Info" else "Bản đồ & Liên hệ"
    val viewRoomsAtBranch: String get() = if (isEn) "View rooms here" else "Xem phòng tại cơ sở này"
    val comingSoonBadge: String get() = if (isEn) "Coming soon" else "Sắp đi vào hoạt động"
    val viewLocationInfo: String get() = if (isEn) "View location & info" else "Xem vị trí & liên hệ"
    val eyebrowFeatured: String get() = if (isEn) "Signature stays" else "Hạng phòng tiêu biểu"
    val titleFeatured: String get() = if (isEn) "Warm, organic comfort" else "Nghỉ dưỡng tinh tế & tiện nghi"
    val actionAllRooms: String get() = if (isEn) "All rooms" else "Tất cả phòng"
    val perNight: String get() = if (isEn) "/ night" else "/ đêm"
    val bookNowShort: String get() = if (isEn) "Book" else "Đặt ngay"
    val eyebrowGallery: String get() = if (isEn) "Real photography" else "Ảnh thực tế từ website"
    val titleGallery: String get() = if (isEn) "Chian Homes Gallery" else "Thư viện hình ảnh Chian Homes"
    val actionViewAll: (Int) -> String
        get() = { count -> if (isEn) "View all ($count)" else "Xem tất cả ($count)" }
    val eyebrowAmenities: String get() = if (isEn) "Thoughtful amenities" else "Tiện ích đồng bộ"
    val titleAmenities: String get() = if (isEn) "Complete stay experience" else "Trải nghiệm trọn vẹn tại Chian"
    val galleryTeaserEyebrow: String get() = "PIXIESET-STYLE GALLERY"
    val galleryTeaserTitle: String
        get() = if (isEn) {
            "Explore all 171 authentic photographs from Hoa Lu & Mua Cave"
        } else {
            "Khám phá trọn bộ 171 ảnh thực tế không gian Hoa Lư & Hang Múa"
        }
    val openGalleryBtn: String get() = if (isEn) "Open Gallery" else "Mở bộ sưu tập Gallery"

    // Amenities
    val amenitiesList: List<Pair<String, String>>
        get() = if (isEn) {
            listOf(
                "Garden Pool" to "All-day outdoor pool & private mini pools",
                "High-Speed Wi-Fi" to "Seamless coverage in every room & cafe",
                "Chian 2 Cafe & Koi" to "Riverside nature cafe, Koi pond & campfire",
                "Local Dining" to "Vietnamese dishes, snacks, cocktails & craft beer",
                "Motorbikes & Tours" to "Scooter rentals & Trang An / Mua Cave tickets",
                "Free Parking" to "24/7 secure parking for bikes and cars",
            )
        } else {
            listOf(
                "Hồ bơi sân vườn" to "Hồ bơi lớn & bể bơi 4 mùa mini riêng",
                "Wi-Fi tốc độ cao" to "Phủ sóng toàn khuôn viên phòng & cafe",
                "Chian 2 Cafe & Koi" to "Cafe ven sông, hồ cá Koi & đốt lửa trại",
                "Nhà hàng địa phương" to "Món Việt, đồ ăn nhẹ, cocktail & bia tươi",
                "Thuê xe & Tour" to "Xe máy, xe đạp & vé Tràng An – Hang Múa",
                "Bãi đỗ xe miễn phí" to "An ninh 24/7 cho cả xe máy và ô tô",
            )
        }

    // Rooms Screen
    val roomsEyebrow: String get() = if (isEn) "Accommodation" else "Danh mục lưu trú"
    val roomsTitle: String get() = if (isEn) "Rooms & Specifications" else "Phòng nghỉ & Thông số khoa học"
    val showCompare: String get() = if (isEn) "Compare" else "So sánh phòng"
    val hideCompare: String get() = if (isEn) "Hide table" else "Ẩn bảng so sánh"
    val compareMatrixTitle: String get() = if (isEn) "Quick spec comparison" else "Bảng so sánh thông số nhanh"
    val colRoom: String get() = if (isEn) "Room" else "Hạng phòng"
    val colArea: String get() = if (isEn) "Area" else "D.Tích"
    val colGuests: String get() = if (isEn) "Max" else "Khách"
    val colRate: String get() = if (isEn) "Rate" else "Giá/đêm"
    val emptyRoomsTitle: String get() = if (isEn) "No rooms match these filters" else "Không có phòng phù hợp bộ lọc"
    val emptyRoomsDesc: String
        get() = if (isEn) "Reset filters to view all Chian Homes rooms." else "Hãy chọn lại cơ sở hoặc số lượng khách để xem đầy đủ các hạng phòng của Chian Homes."
    val resetFilters: String get() = if (isEn) "Reset filters" else "Đặt lại bộ lọc"
    val areaLabel: String get() = if (isEn) "Area" else "Diện tích"
    val capacityLabel: String get() = if (isEn) "Capacity" else "Sức chứa"
    val maxGuestsValue: (Int) -> String
        get() = { g -> if (isEn) "Up to $g" else "Tối đa $g khách" }
    val bedLabel: String get() = if (isEn) "Bedding" else "Giường"
    val estimateNights: (Int, String) -> String
        get() = { n, total -> if (isEn) "Est. $n nights: $total" else "Ước tính $n đêm: $total" }
    val detailBtn: String get() = if (isEn) "Details" else "Chi tiết"
    val bookBtn: String get() = if (isEn) "Book now" else "Đặt phòng"

    // Room Detail
    val photoBadge: (Int, Int) -> String
        get() = { cur, total -> if (isEn) "Photo $cur/$total • Tap to zoom" else "Ảnh $cur/$total • Chạm để phóng to" }
    val roomsCountSuffix: (Int) -> String
        get() = { c -> if (isEn) "$c UNITS" else "$c PHÒNG" }
    val privatePatioBadge: String get() = if (isEn) "Private garden / Balcony" else "Vườn riêng / Ban công"
    val privateMiniPoolBadge: String get() = if (isEn) "Private 4-season mini pool" else "Bể bơi 4 mùa mini riêng"
    val roomAmenitiesTitle: String get() = if (isEn) "In-room amenities" else "Tiện nghi đi kèm trong phòng"
    val locationCheckInTitle: String get() = if (isEn) "Location & Check-in" else "Địa điểm & Giờ nhận phòng"
    val addressLabel: String get() = if (isEn) "Address" else "Địa chỉ"
    val chooseBookRoom: String get() = if (isEn) "Book this room" else "Chọn đặt phòng này"

    // Gallery Screen (Pixieset)
    val galleryCoverEyebrow: String get() = "NINH BINH • HOA LU & MUA CAVE"
    val galleryCoverTitle: String get() = "Chian Homes"
    val galleryCoverSubtitle: String
        get() = if (isEn) "MEDITERRANEAN NATURE COLLECTION" else "BỘ SƯU TẬP KIẾN TRÚC & THIÊN NHIÊN"
    val galleryCoverCta: String get() = if (isEn) "VIEW COLLECTION" else "XEM BỘ SƯU TẬP"
    val photosCountLabel: (Int) -> String
        get() = { n -> if (isEn) "$n PHOTOS" else "$n ẢNH" }
    val allPhotosTab: String get() = if (isEn) "ALL" else "TẤT CẢ"
    val layoutGrid: String get() = if (isEn) "Grid" else "Lưới"
    val layoutLookbook: String get() = if (isEn) "Editorial" else "Tạp chí"
    val doubleTapHint: String get() = if (isEn) "Double-tap to zoom" else "Chạm đúp để phóng to"

    // Booking Screen
    val bookingEyebrow: String get() = if (isEn) "Reservations & Payment" else "Đặt phòng & Thanh toán"
    val bookingTitle: String get() = if (isEn) "Reservations & Payment" else "Đặt phòng & Thanh toán"
    val tabKiotViet: String get() = if (isEn) "Chian Homestay" else "Chian Homestay"
    val tabKiotVietHotel: String get() = if (isEn) "Chian Hotel" else "Chian Hotel"
    val kiotVietInfoBanner: String
        get() = if (isEn) {
            "Direct online booking & QR payment for Chian Homestay (45 Dinh Dien, Hoa Lu)."
        } else {
            "Đặt phòng trực tuyến & thanh toán QR chính thức cho Chian Homestay (45 Đinh Điền, Hoa Lư)."
        }
    val kiotVietHotelInfoBanner: String
        get() = if (isEn) {
            "Direct online booking portal for Chian Hotel — 75 Trinh Tu St, Hoa Lu, Ninh Binh."
        } else {
            "Trang đặt phòng trực tuyến chính thức cho Chian Hotel — 75 Đường Trịnh Tú, TP. Hoa Lư, Ninh Bình."
        }
    val reloadBtn: String get() = if (isEn) "Reload" else "Tải lại"
    val openBrowserBtn: String get() = if (isEn) "Browser" else "Trình duyệt"
    val loadingKiotViet: String
        get() = if (isEn) "Loading booking portal..." else "Đang tải trang đặt phòng..."
    val step1Room: String get() = if (isEn) "1. Select room type" else "1. Chọn hạng phòng"
    val step2Dates: String get() = if (isEn) "2. Check-in date & Guests" else "2. Ngày nhận phòng & Số khách"
    val step3AddOns: String get() = if (isEn) "3. Optional services" else "3. Dịch vụ cộng thêm (Tùy chọn)"
    val step4Contact: String get() = if (isEn) "4. Contact & Confirmation" else "4. Thông tin liên hệ & Xác nhận"
    val checkInLabel: String get() = if (isEn) "Check-in" else "Nhận"
    val checkOutLabel: String get() = if (isEn) "Check-out" else "Trả"
    val adultsLabel: String get() = if (isEn) "Adults" else "Người lớn"
    val adultsHint: String get() = if (isEn) "Age 12 and above" else "Từ 12 tuổi trở lên"
    val childrenLabel: String get() = if (isEn) "Children" else "Trẻ em"
    val childrenHint: String get() = if (isEn) "Under 12 years old" else "Dưới 12 tuổi đi cùng gia đình"
    val fullNameLabel: String get() = if (isEn) "Full name *" else "Họ và tên *"
    val phoneLabel: String get() = if (isEn) "Phone / Zalo *" else "Số điện thoại / Zalo *"
    val emailOptLabel: String get() = if (isEn) "Email (optional)" else "Email (không bắt buộc)"
    val noteLabel: String
        get() = if (isEn) "Special requests (early check-in, vegetarian...)" else "Yêu cầu thêm (nhận phòng sớm, ăn chay...)"
    val roomSubtotalLabel: String get() = if (isEn) "Room total" else "Tiền phòng"
    val addOnsSubtotalLabel: String get() = if (isEn) "Add-on services" else "Dịch vụ cộng thêm"
    val grandTotalLabel: String get() = if (isEn) "Estimated total" else "Tổng chi phí dự kiến"
    val submitSlipBtn: String get() = if (isEn) "Create booking slip" else "Tạo phiếu đặt phòng"
    val confirmSlipTitle: (String) -> String
        get() = { code -> if (isEn) "Booking slip $code created" else "Đã tạo phiếu đặt phòng $code" }
    val confirmSlipHint: String
        get() = if (isEn) "Send this slip directly to Chian Homes reception for instant confirmation:" else "Gửi ngay phiếu này cho lễ tân Chian Homes để xác nhận giữ phòng nhanh nhất:"
    val dismissText: String get() = if (isEn) "Dismiss" else "Đóng thông báo"
    val savedSlipsEyebrow: String get() = if (isEn) "Saved on device" else "Lưu trên thiết bị"
    val savedSlipsTitle: String get() = if (isEn) "Recent booking slips" else "Phiếu đặt phòng gần đây"
    val resendEmailBtn: String get() = if (isEn) "Resend Email" else "Gửi lại qua Email"
    val bookViaKiotVietHint: String
        get() = if (isEn) "Ready to pay now? Switch to Chian Homestay booking" else "Muốn chốt & thanh toán ngay? Mở mục Chian Homestay"
    val nameValidationErr: String get() = if (isEn) "Please enter your full name." else "Vui lòng nhập họ tên khách hàng."
    val phoneValidationErr: String get() = if (isEn) "Please enter a valid phone number." else "Vui lòng nhập số điện thoại liên hệ hợp lệ."

    // Contact Screen
    val contactEyebrow: String get() = if (isEn) "About & Contact" else "Giới thiệu & Liên hệ"
    val contactTitle: String get() = if (isEn) "Chian Homes Ninh Binh" else "Chian Homes Ninh Bình"
    val storyTitle: String get() = if (isEn) "The Chian Homes Story" else "Câu chuyện của Chian Homes"
    val storyBody: String
        get() = if (isEn) {
            "Chian Homes brings a calm, nature-first stay with warm architecture, refreshing pools, and a riverside cafe in Hoa Lu – Mua Cave, Ninh Binh. Every room spec, photo album, and live reservation flow is organized cleanly for effortless trip planning."
        } else {
            "Chian Homes mang đến mô hình lưu trú kết hợp không gian xanh, hồ bơi thư giãn và cafe thiên nhiên ngay tại vùng di sản Hoa Lư – Hang Múa, Ninh Bình. Mọi thông tin phòng nghỉ, thư viện ảnh và đặt phòng trực tuyến được tổng hợp khoa học giúp du khách lên kế hoạch chuyến đi dễ dàng."
        }
    val websiteCardTitle: String get() = if (isEn) "chianhomes.com Web Portal" else "Cổng thông tin chianhomes.com"
    val websiteCardBody: String
        get() = if (isEn) "Open the official website directly or verify live server status." else "Truy cập trực tiếp website hoặc kiểm tra trạng thái kết nối máy chủ web của Chian Homes."
    val openWebBtn: String get() = if (isEn) "Open Website" else "Mở website"
    val checkWebBtn: String get() = if (isEn) "Check Status" else "Kiểm tra web"
    val checkingWeb: String get() = if (isEn) "Checking connection to chianhomes.com..." else "Đang kiểm tra kết nối tới chianhomes.com..."
    val addressesEyebrow: String get() = if (isEn) "Our locations" else "Hệ thống cơ sở Chian"
    val addressesTitle: String get() = if (isEn) "Maps & Directions" else "Bản đồ & Chỉ đường"
    val openMapsBtn: String get() = if (isEn) "Directions on Google Maps" else "Chỉ đường trên Google Maps"
    val faqEyebrow: String get() = if (isEn) "Quick answers" else "Giải đáp nhanh"
    val faqTitle: String get() = if (isEn) "Stay Policies" else "Chính sách lưu trú"
    val closeBtn: String get() = if (isEn) "Close" else "Đóng"

    // Filter labels
    fun label(filter: RoomFilterBranch): String = if (isEn) {
        when (filter) {
            RoomFilterBranch.ALL -> "All branches"
            RoomFilterBranch.CHIAN_1 -> "Chian 1 Hoa Lu"
            RoomFilterBranch.CHIAN_HOTEL -> "Chian Hotel"
            RoomFilterBranch.FAVORITES -> "Favorites"
        }
    } else filter.label

    fun label(filter: CapacityFilter): String = if (isEn) {
        when (filter) {
            CapacityFilter.ANY -> "Any guests"
            CapacityFilter.COUPLE -> "2 guests"
            CapacityFilter.FAMILY -> "3–4 guests"
        }
    } else filter.label

    fun label(filter: GalleryBranchFilter): String = if (isEn) {
        when (filter) {
            GalleryBranchFilter.ALL -> "ALL"
            GalleryBranchFilter.CHIAN_1 -> "CHIAN 1"
            GalleryBranchFilter.CHIAN_2 -> "CHIAN 2"
            GalleryBranchFilter.CHIAN_HOTEL -> "CHIAN HOTEL"
        }
    } else when (filter) {
        GalleryBranchFilter.ALL -> "TẤT CẢ"
        GalleryBranchFilter.CHIAN_1 -> "CHIAN 1"
        GalleryBranchFilter.CHIAN_2 -> "CHIAN 2"
        GalleryBranchFilter.CHIAN_HOTEL -> "CHIAN HOTEL"
    }

    fun label(album: GalleryAlbum): String = if (isEn) {
        when (album) {
            GalleryAlbum.EXTERIOR_DAY -> "Day Exterior"
            GalleryAlbum.EXTERIOR_NIGHT -> "Night Glow"
            GalleryAlbum.ROOM_A -> "A Class"
            GalleryAlbum.ROOM_FAMILY -> "Family Suite"
            GalleryAlbum.ROOM_B -> "B Class"
            GalleryAlbum.ROOM_C1 -> "C1 Panorama"
            GalleryAlbum.ROOM_C -> "C Class"
            GalleryAlbum.CHIAN_2_NATURE -> "Mua Cave Cafe"
        }
    } else album.label

    fun branchShort(branchId: BranchId): String = if (isEn) {
        when (branchId) {
            BranchId.CHIAN_1 -> "Chian 1 Hoa Lu"
            BranchId.CHIAN_2 -> "Chian 2 Mua Cave"
            BranchId.CHIAN_HOTEL -> "Chian Hotel"
        }
    } else branchId.shortLabel

    fun branchName(branch: PropertyBranch): String = if (isEn) {
        when (branch.id) {
            BranchId.CHIAN_1 -> "Chian 1 • Hoa Lu Homestay"
            BranchId.CHIAN_2 -> "Chian 2 • Mua Cave & Dorm"
            BranchId.CHIAN_HOTEL -> "Chian Hotel • 75 Trinh Tu"
        }
    } else branch.name

    fun branchAddress(branch: PropertyBranch): String = if (isEn) {
        when (branch.id) {
            BranchId.CHIAN_1 -> "45 Dinh Dien St, Tan Thanh Ward, Hoa Lu City, Ninh Binh"
            BranchId.CHIAN_2 -> "Mua Cave Area, Khe Ha Village, Hoa Lu City, Ninh Binh"
            BranchId.CHIAN_HOTEL -> "75 Trinh Tu St, Xuan Thanh Urban Area, Hoa Lu City, Ninh Binh"
        }
    } else branch.address

    fun branchDistanceNote(branch: PropertyBranch): String = if (isEn) {
        when (branch.id) {
            BranchId.CHIAN_1 -> "Hoa Lu Center • 45 Dinh Dien"
            BranchId.CHIAN_2 -> "100m to Mua Cave • Sao Khe River"
            BranchId.CHIAN_HOTEL -> "Coming soon • 75 Trinh Tu"
        }
    } else branch.distanceNote

    fun branchHighlights(branch: PropertyBranch): List<String> = if (isEn) {
        when (branch.id) {
            BranchId.CHIAN_1 -> listOf(
                "Private 4-season mini pools in A Class & Family",
                "Terracotta roofs & white breeze-block walkways",
                "10 boutique rooms: A, B, C, C1 & Family",
                "Deposit via Zalo/Website & live Video Call tour",
            )
            BranchId.CHIAN_2 -> listOf(
                "Only 100m from the Hang Mua tourist site",
                "Right beside the scenic Sao Khe River",
                "Natural Koi pond, white sand yard & bonfire stage",
                "Cafe paired with 8 private-partition dorm cabins",
            )
            BranchId.CHIAN_HOTEL -> listOf(
                "Opening soon at 75 Trinh Tu Street",
                "Central Xuan Thanh Urban Area, Hoa Lu",
                "Easy access to Trang An & Hoa Lu Old Town",
                "Warm modern boutique comfort by Chian Homes",
            )
        }
    } else branch.highlights

    fun roomName(room: RoomType): String = if (isEn) {
        when (room.id) {
            "a_class" -> "A Class Room"
            "family_room" -> "Family Room"
            "b_class" -> "B Class Room"
            "c1_class" -> "C1 Panorama Room"
            "c_class" -> "C Class Room"
            "chian2_dorm" -> "Chian 2 Dorm Cabin"
            else -> room.name
        }
    } else room.name

    fun roomSubtitle(room: RoomType): String = if (isEn) {
        when (room.id) {
            "a_class" -> "Private 4-season mini pool beside the main pool"
            "family_room" -> "Two spacious beds for 4 guests with private mini pool"
            "b_class" -> "Two beds for 3 guests with indoor garden greenery"
            "c1_class" -> "Corner room with panoramic pool & garden window"
            "c_class" -> "Warm minimalist retreat facing the lush garden"
            "chian2_dorm" -> "8 private-partition dorm cabins beside Sao Khe River"
            else -> room.subtitle
        }
    } else room.subtitle

    fun roomBedSummary(room: RoomType): String = if (isEn) {
        when (room.id) {
            "a_class", "c1_class", "c_class" -> "1 King Bed (1.8 × 2m)"
            "family_room" -> "1 Queen (1.6m) + 1 Double (1.5m)"
            "b_class" -> "1 Queen (1.6m) + 1 Single (1.2m)"
            "chian2_dorm" -> "1 Private Partition Cabin"
            else -> room.bedSummary
        }
    } else room.bedSummary

    fun roomView(room: RoomType): String = if (isEn) {
        when (room.id) {
            "a_class", "family_room" -> "Next to main pool"
            "b_class", "c_class" -> "Garden view"
            "c1_class" -> "Panorama pool & garden"
            "chian2_dorm" -> "Koi pond & river"
            else -> room.viewType
        }
    } else room.viewType

    fun roomBadge(room: RoomType): String? {
        val orig = room.badge ?: return null
        if (!isEn) return orig
        return when (room.id) {
            "a_class" -> "Private Mini Pool"
            "family_room" -> "Family • 4 Guests"
            "c1_class" -> "Panorama Corner"
            "c_class" -> "Best Value"
            "chian2_dorm" -> "100m to Mua Cave"
            else -> orig
        }
    }

    fun roomDescription(room: RoomType): String = if (isEn) {
        when (room.id) {
            "a_class" -> "A Class (2 rooms) features a private 4-season mini pool inside the unit and a private garden patio with cafe chairs. Located directly next to the main pool with separated wash basin, WC, and shower."
            "family_room" -> "Ideal for families or groups of 4. Includes a 1.5×2m and a 1.6×2m bed, direct access beside the main pool, a private 4-season mini pool, and a lush private cafe garden."
            "b_class" -> "Our most spacious room at 28m² (3 rooms) with garden views and an indoor green corner right beside the bed. Equipped with a 1.6×2m bed, a 1.2×2m bed, and separated bathroom zones."
            "c1_class" -> "C1 Class (2 rooms) is a sought-after corner room with a wide panoramic window overlooking both the swimming pool and garden, plus a private cafe patio."
            "c_class" -> "Our value-favorite boutique room (2 rooms) at Chian 1 featuring natural wood finishes, separated WC/shower/vanity, and a private garden patio with cafe seating."
            "chian2_dorm" -> "A nature cafe combined with a 8-cabin private-partition dorm. Features a natural Koi pond, white sand courtyard, open-air dining garden, party & bonfire stage — just 100m from Hang Mua."
            else -> room.description
        }
    } else room.description

    fun roomAmenities(room: RoomType): List<String> = if (isEn) {
        when (room.id) {
            "a_class" -> listOf(
                "Private 4-season mini pool inside room",
                "Private garden patio with cafe seating",
                "Separated wash basin, WC & shower",
                "1.8×2m bed, wardrobe & work desk",
                "AC, mini fridge, hair dryer & electric kettle",
                "Bedside lamp & indoor slippers",
            )
            "family_room" -> listOf(
                "Private 4-season mini pool inside room",
                "Private garden patio with cafe seating",
                "Separated wash basin, WC & shower",
                "1.5×2m & 1.6×2m comfortable beds",
                "AC, mini fridge, hair dryer & electric kettle",
                "Bedside lamp & indoor slippers",
            )
            "b_class" -> listOf(
                "Indoor green landscape beside the bed",
                "Private garden patio with cafe seating",
                "Separated wash basin, WC & shower",
                "1.6×2m bed + 1.2×2m single bed",
                "AC, mini fridge, hair dryer & electric kettle",
                "Work desk, wardrobe & slippers",
            )
            "c1_class" -> listOf(
                "Panoramic corner window over pool & garden",
                "Private garden patio with cafe seating",
                "Separated wash basin, WC & shower",
                "1.8×2m bed, work desk & wardrobe",
                "AC, mini fridge, hair dryer & electric kettle",
                "Bedside lamp & indoor slippers",
            )
            "c_class" -> listOf(
                "Private garden patio with cafe seating",
                "Separated wash basin, WC & shower",
                "1.8×2m bed, wardrobe & work desk",
                "AC, mini fridge, hair dryer & electric kettle",
                "Bedside lamp & indoor slippers",
                "Best weekday direct rate",
            )
            "chian2_dorm" -> listOf(
                "8 dorm cabins with private partitions",
                "Only 100m from Hang Mua entrance",
                "Beside Sao Khe River with open view",
                "Natural Koi pond & white sand yard",
                "Party stage & evening bonfire space",
                "On-site cafe, beer garden & dining",
            )
            else -> room.amenities
        }
    } else room.amenities

    fun addOnTitle(service: AddOnService): String = if (isEn) {
        when (service.id) {
            "motorbike" -> "Motorbike rental (Scooter / Manual)"
            "laundry" -> "Laundry & dry cleaning"
            "vip_party" -> "VIP Private poolside party"
            "tour_trangan" -> "Tours & attraction tickets"
            else -> service.title
        }
    } else service.title

    fun addOnDesc(service: AddOnService): String = if (isEn) {
        when (service.id) {
            "motorbike" -> "Flexible scooter or manual bikes available at Chian 1 & 2."
            "laundry" -> "Dry cleaning and crisp ironing with modern machines."
            "vip_party" -> "Private evening setup & warm lighting beside the main pool."
            "tour_trangan" -> "Guided Ninh Binh tours, Trang An boat & Mua Cave tickets."
            else -> service.description
        }
    } else service.description

    fun addOnUnit(service: AddOnService): String = if (isEn) {
        when (service.id) {
            "motorbike" -> "/ day"
            "laundry" -> "/ load"
            "vip_party" -> "/ pack"
            "tour_trangan" -> "/ guest"
            else -> service.unitLabel
        }
    } else service.unitLabel

    fun policyQuestion(faq: PolicyFaq): String = if (isEn) {
        when (faq.id) {
            "deposit" -> "How do deposits & room verification work?"
            "checkin" -> "What are check-in and check-out times?"
            "services" -> "What extra guest services are offered?"
            "chian2" -> "What makes Chian 2 Mua Cave special?"
            else -> faq.question
        }
    } else faq.question

    fun policyAnswer(faq: PolicyFaq): String = if (isEn) {
        when (faq.id) {
            "deposit" -> "Chian Homes accepts bookings directly inside this app, www.chianhomes.com, or Zalo hotline (+84 973 030 110). Video calls with staff are welcome before confirming."
            "checkin" -> "Check-in is from 14:00 and check-out is before 12:00 noon. Early arrivals may store luggage at reception and relax by the pool or at Chian 2 Cafe."
            "services" -> "We provide private VIP poolside evening parties, motorbike rentals (scooter/manual), laundry & pressing, and tour/ticket booking across Ninh Binh."
            "chian2" -> "Located just 100m from Hang Mua along the Sao Khe River, Chian 2 combines a nature cafe & beer garden with a Koi pond, white sand courtyard, bonfire stage, and 8 private dorm cabins."
            else -> faq.answer
        }
    } else faq.answer

    fun photoTitle(photo: GalleryPhoto): String {
        if (!isEn) return photo.title
        val num = photo.title.substringAfter("#", "")
        val suffix = if (num.isNotEmpty()) " #$num" else ""
        return "${label(photo.album)}$suffix"
    }
}
