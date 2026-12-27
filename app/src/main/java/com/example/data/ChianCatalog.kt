package com.example.data

import com.example.R
import com.example.model.AddOnService
import com.example.model.BranchId
import com.example.model.GalleryPhoto
import com.example.model.NearbyAttraction
import com.example.model.PolicyFaq
import com.example.model.PropertyBranch
import com.example.model.RoomType
import java.text.NumberFormat
import java.util.Locale

object ChianCatalog {
    const val WEBSITE_URL = "https://www.chianhomes.com"
    const val HOTLINE_DISPLAY = "0973 030 110"
    const val HOTLINE_URI = "tel:+84973030110"
    const val SMS_URI = "smsto:+84973030110"
    const val EMAIL_ADDRESS = "chianhomes@gmail.com"
    const val RATING_SCORE = "9.2"
    const val REVIEW_COUNT = 248

    val branches: List<PropertyBranch> = listOf(
        PropertyBranch(
            id = BranchId.CHIAN_1,
            name = "Chian 1 • Homestay Hoa Lư",
            subtitle = "Hồ bơi sân vườn & Phố cổ Hoa Lư",
            address = "45 Đường Đinh Điền, Phường Tân Thành, TP. Hoa Lư, Ninh Bình",
            geoUri = "geo:20.2665,105.9619?q=45+Đinh+Điền,+Hoa+Lư,+Ninh+Bình",
            highlights = listOf(
                "Bể bơi 4 mùa mini riêng tại hạng A & Family",
                "Kiến trúc mái ngói đỏ & tường gạch hoa gió",
                "10 phòng nghỉ: A, B, C, C1 & Family",
                "Hỗ trợ đặt cọc Zalo/Website & Video Call xem phòng",
            ),
            checkInTime = "14:00",
            checkOutTime = "12:00",
            distanceNote = "Trung tâm Hoa Lư • 45 Đinh Điền",
            imageRes = R.drawable.real_chian1_day,
        ),
        PropertyBranch(
            id = BranchId.CHIAN_2,
            name = "Chian 2 • Mua Cave & Dorm",
            subtitle = "Cafe, Bể cá Koi, Bãi cát trắng & Dorm 8 cabin",
            address = "Khu du lịch Hang Múa, Thôn Khê Hạ, TP. Hoa Lư, Ninh Bình",
            geoUri = "geo:20.2314,105.9372?q=Hang+Múa,+Khê+Hạ,+Hoa+Lư,+Ninh+Bình",
            highlights = listOf(
                "Cách khu du lịch Hang Múa chỉ 100m",
                "Sát sông Sào Khê với view mặt sông thoáng đãng",
                "Bể cá thủy sinh tự nhiên (Koi), bãi cát trắng & lửa trại",
                "Mô hình Cafe kết hợp Dorm 8 cabin ngủ riêng tư",
            ),
            checkInTime = "14:00",
            checkOutTime = "12:00",
            distanceNote = "Cách Hang Múa 100m • Ven sông Sào Khê",
            imageRes = R.drawable.real_chian2_aerial,
        ),
        PropertyBranch(
            id = BranchId.CHIAN_HOTEL,
            name = "Chian Hotel • 75 Trịnh Tú",
            subtitle = "Khách sạn boutique sắp đi vào hoạt động",
            address = "75 Đường Trịnh Tú, Khu đô thị Xuân Thành, TP. Hoa Lư, Ninh Bình",
            geoUri = "geo:20.2732,105.9641?q=75+Trịnh+Tú,+Hoa+Lư,+Ninh+Bình",
            highlights = listOf(
                "Sắp đi vào hoạt động tại 75 Trịnh Tú",
                "Vị trí trung tâm KĐT Xuân Thành, Hoa Lư",
                "Thuận tiện di chuyển Tràng An, Phố cổ Hoa Lư",
                "Phong cách lưu trú hiện đại, ấm cúng chuẩn Chian",
            ),
            checkInTime = "14:00",
            checkOutTime = "12:00",
            distanceNote = "Sắp khai trương • 75 Trịnh Tú",
            imageRes = R.drawable.real_chian1_night_walk,
            isComingSoon = true,
        ),
    )

    val rooms: List<RoomType> = listOf(
        RoomType(
            id = "a_class",
            branchId = BranchId.CHIAN_1,
            name = "Phòng A Class",
            subtitle = "Bể bơi 4 mùa mini riêng & cửa vào sát hồ bơi lớn",
            areaSqm = 25,
            maxGuests = 2,
            bedSummary = "1 Giường 1m8 x 2m",
            viewType = "Sát hồ bơi lớn",
            pricePerNightVnd = 900_000L,
            originalPricePerNightVnd = 1_100_000L,
            roomCount = 2,
            hasBathtub = true,
            hasBalcony = true,
            description = "Phòng A Class (2 căn) nổi bật với bể bơi 4 mùa mini riêng ngay trong phòng và vườn cây riêng tư có bàn ghế cafe. Vị trí cửa vào sát hồ bơi lớn, bồn rửa mặt, WC và nhà tắm chia tách biệt.",
            amenities = listOf(
                "Bể bơi 4 mùa mini riêng trong phòng",
                "Vườn cây riêng tư có bàn ghế cafe",
                "WC, bồn rửa mặt & nhà tắm tách biệt",
                "Giường 1m8x2m, tủ quần áo, bàn làm việc",
                "Điều hòa, tủ lạnh, máy sấy, ấm siêu tốc",
                "Đèn ngủ & dép đi trong phòng",
            ),
            imageRes = R.drawable.real_room_a,
            galleryImages = listOf(
                R.drawable.real_room_a,
                R.drawable.real_room_a_patio,
                R.drawable.real_chian1_walkway,
                R.drawable.real_hero_night,
            ),
            badge = "Bể bơi mini riêng",
        ),
        RoomType(
            id = "family_room",
            branchId = BranchId.CHIAN_1,
            name = "Phòng Family",
            subtitle = "2 giường lớn cho 4 khách kèm bể bơi mini riêng",
            areaSqm = 25,
            maxGuests = 4,
            bedSummary = "1 Giường 1m6 + 1 Giường 1m5",
            viewType = "Sát hồ bơi lớn",
            pricePerNightVnd = 1_400_000L,
            originalPricePerNightVnd = 1_600_000L,
            roomCount = 1,
            hasBathtub = true,
            hasBalcony = true,
            description = "Lựa chọn lý tưởng cho gia đình hoặc nhóm 4 bạn. Gồm 1 giường 1m5x2m và 1 giường 1m6x2m, cửa vào sát hồ bơi lớn, kèm bể bơi 4 mùa mini riêng trong phòng và vườn cây cafe riêng tư.",
            amenities = listOf(
                "Bể bơi 4 mùa mini riêng trong phòng",
                "Vườn cây riêng tư có bàn ghế cafe",
                "WC, bồn rửa mặt & nhà tắm tách biệt",
                "Giường 1m5x2m & 1m6x2m rộng rãi",
                "Điều hòa, tủ lạnh, máy sấy, ấm siêu tốc",
                "Đèn ngủ & dép đi trong phòng",
            ),
            imageRes = R.drawable.real_room_family,
            galleryImages = listOf(
                R.drawable.real_room_family,
                R.drawable.real_room_family_bath,
                R.drawable.real_room_a_patio,
                R.drawable.real_chian1_day,
            ),
            badge = "Gia đình 4 khách",
        ),
        RoomType(
            id = "b_class",
            branchId = BranchId.CHIAN_1,
            name = "Phòng B Class",
            subtitle = "2 giường cho 3 khách, tiểu cảnh trong phòng",
            areaSqm = 28,
            maxGuests = 3,
            bedSummary = "1 Giường 1m6 + 1 Giường 1m2",
            viewType = "View vườn cây",
            pricePerNightVnd = 900_000L,
            originalPricePerNightVnd = 1_100_000L,
            roomCount = 3,
            hasBathtub = false,
            hasBalcony = true,
            description = "Diện tích rộng rãi nhất 28m² (3 căn) với view vườn cây và tiểu cảnh xanh ngay cạnh giường. Trang bị 1 giường 1m6x2m và 1 giường 1m2x2m, khu vực rửa mặt/WC/tắm tách biệt.",
            amenities = listOf(
                "Tiểu cảnh xanh trong phòng cạnh giường",
                "Vườn cây riêng tư có bàn ghế cafe",
                "WC, bồn rửa mặt & nhà tắm tách biệt",
                "1 giường 1m6x2m + 1 giường 1m2x2m",
                "Điều hòa, tủ lạnh, máy sấy, ấm điện",
                "Bàn làm việc, tủ quần áo, dép trong phòng",
            ),
            imageRes = R.drawable.real_room_b,
            galleryImages = listOf(
                R.drawable.real_room_b,
                R.drawable.real_chian1_walkway,
                R.drawable.real_chian1_roofs,
            ),
        ),
        RoomType(
            id = "c1_class",
            branchId = BranchId.CHIAN_1,
            name = "Phòng C1 Class",
            subtitle = "Căn góc có cửa sổ panorama view bể bơi & vườn",
            areaSqm = 23,
            maxGuests = 2,
            bedSummary = "1 Giường 1m8 x 2m",
            viewType = "Panorama bể bơi & vườn",
            pricePerNightVnd = 700_000L,
            originalPricePerNightVnd = 900_000L,
            roomCount = 2,
            hasBathtub = false,
            hasBalcony = true,
            description = "Phòng C1 Class (2 căn) là căn góc đặc biệt sở hữu khung cửa sổ panorama rộng thoáng nhìn thẳng ra bể bơi và khu vườn xanh mát, kèm vườn cây riêng tư có bàn ghế cafe.",
            amenities = listOf(
                "Cửa sổ panorama view bể bơi & vườn",
                "Vườn cây riêng tư có bàn ghế cafe",
                "WC, bồn rửa mặt & nhà tắm tách biệt",
                "Giường 1m8x2m, bàn làm việc, tủ đồ",
                "Điều hòa, tủ lạnh, máy sấy, ấm siêu tốc",
                "Đèn ngủ & dép đi trong phòng",
            ),
            imageRes = R.drawable.real_room_c1,
            galleryImages = listOf(
                R.drawable.real_room_c1,
                R.drawable.real_room_c,
                R.drawable.real_chian1_night_walk,
            ),
            badge = "Căn góc Panorama",
        ),
        RoomType(
            id = "c_class",
            branchId = BranchId.CHIAN_1,
            name = "Phòng C Class",
            subtitle = "Không gian tối giản ấm cúng view vườn cây",
            areaSqm = 23,
            maxGuests = 2,
            bedSummary = "1 Giường 1m8 x 2m",
            viewType = "View vườn cây",
            pricePerNightVnd = 600_000L,
            originalPricePerNightVnd = 800_000L,
            roomCount = 2,
            hasBathtub = false,
            hasBalcony = true,
            description = "Hạng phòng tiết kiệm được yêu thích (2 căn) tại Chian 1 với đầy đủ tiện nghi chuẩn boutique, vườn cây riêng tư có bàn ghế cafe ngay trước cửa phòng.",
            amenities = listOf(
                "Vườn cây riêng tư có bàn ghế cafe",
                "WC, bồn rửa mặt & nhà tắm tách biệt",
                "Giường 1m8x2m, tủ quần áo, bàn làm việc",
                "Điều hòa, tủ lạnh, máy sấy, ấm siêu tốc",
                "Đèn ngủ & dép đi trong phòng",
                "Mức giá ngày thường ưu đãi nhất",
            ),
            imageRes = R.drawable.real_room_c,
            galleryImages = listOf(
                R.drawable.real_room_c,
                R.drawable.real_room_a_patio,
                R.drawable.real_chian1_day,
            ),
            badge = "Giá tốt nhất",
        ),
        RoomType(
            id = "chian2_dorm",
            branchId = BranchId.CHIAN_2,
            name = "Cabin Dorm Chian 2",
            subtitle = "8 cabin ngủ vách ngăn riêng tư sát sông Sào Khê",
            areaSqm = 20,
            maxGuests = 1,
            bedSummary = "1 Cabin ngủ có vách ngăn riêng",
            viewType = "Bể cá Koi & sông Sào Khê",
            pricePerNightVnd = 280_000L,
            roomCount = 8,
            hasBathtub = false,
            hasBalcony = true,
            description = "Mô hình Cafe kết hợp homestay phòng nghỉ tập thể (dorm) gồm 8 cabin ngủ có vách ngăn riêng tư. Khuôn viên có bể cá Koi tự nhiên, bãi cát trắng, sân vườn ăn uống, sân khấu đốt lửa trại — chỉ cách Hang Múa 100m.",
            amenities = listOf(
                "8 cabin ngủ có vách ngăn riêng tư",
                "Cách khu du lịch Hang Múa 100m",
                "Sát sông Sào Khê view mặt sông",
                "Bể cá thủy sinh (Koi) & bãi cát trắng",
                "Sân khấu tổ chức tiệc & lửa trại",
                "Cafe, Beer Garden & ẩm thực tại chỗ",
            ),
            imageRes = R.drawable.real_chian2_aerial,
            galleryImages = listOf(
                R.drawable.real_chian2_aerial,
                R.drawable.real_chian2_koi,
                R.drawable.real_chian2_bar,
            ),
            badge = "Cách Hang Múa 100m",
        ),
    )

    val websiteGallery: List<GalleryPhoto> = listOf(
        GalleryPhoto("g1", "Mặt tiền Chian 1 ban ngày", "Ngoại thất", R.drawable.real_chian1_day, BranchId.CHIAN_1),
        GalleryPhoto("g2", "Chian 1 lên đèn buổi tối", "Ngoại thất đêm", R.drawable.real_hero_night, BranchId.CHIAN_1),
        GalleryPhoto("g3", "Lối đi gạch hoa gió", "Sân vườn", R.drawable.real_chian1_walkway, BranchId.CHIAN_1),
        GalleryPhoto("g4", "Góc mái ngói đỏ từ trên cao", "Toàn cảnh", R.drawable.real_chian1_roofs, BranchId.CHIAN_1),
        GalleryPhoto("g5", "Lối vào rực ánh đèn vàng", "Ngoại thất đêm", R.drawable.real_chian1_night_walk, BranchId.CHIAN_1),
        GalleryPhoto("g6", "Góc cafe riêng tư trước phòng", "Phòng A Class", R.drawable.real_room_a_patio, BranchId.CHIAN_1),
        GalleryPhoto("g7", "Toàn cảnh Chian 2 ven sông Sào Khê", "Chian 2 Hang Múa", R.drawable.real_chian2_aerial, BranchId.CHIAN_2),
        GalleryPhoto("g8", "Bể cá Koi & bãi cát trắng", "Chian 2 Hang Múa", R.drawable.real_chian2_koi, BranchId.CHIAN_2),
        GalleryPhoto("g9", "Quầy bar thiên nhiên", "Chian 2 Cafe", R.drawable.real_chian2_bar, BranchId.CHIAN_2),
    )

    val attractions: List<NearbyAttraction> = listOf(
        NearbyAttraction(
            id = "hang_mua",
            name = "Khu du lịch Hang Múa",
            distanceKm = "100 m",
            travelTime = "2 phút đi bộ",
            transportHint = "Từ Chian 2",
            summary = "Chian 2 nằm ngay sát Hang Múa — rất thuận tiện leo đỉnh Ngọa Long đón bình minh & hoàng hôn.",
        ),
        NearbyAttraction(
            id = "hoa_lu_town",
            name = "Phố cổ Hoa Lư & Hồ Kỳ Lân",
            distanceKm = "700 m",
            travelTime = "3 phút xe máy",
            transportHint = "Từ Chian 1",
            summary = "Khu phố đi bộ tái hiện kiến trúc cổ rực rỡ đèn lồng về đêm, chợ ẩm thực và bến thuyền.",
        ),
        NearbyAttraction(
            id = "trang_an",
            name = "Quần thể Danh thắng Tràng An",
            distanceKm = "6,5 km",
            travelTime = "12 phút di chuyển",
            transportHint = "Xe máy / Taxi",
            summary = "Di sản thế giới kép với hành trình ngồi đò xuyên hang động đá vôi và các đền cổ linh thiêng.",
        ),
        NearbyAttraction(
            id = "tam_coc",
            name = "Tam Cốc – Bích Động",
            distanceKm = "2,2 km",
            travelTime = "6 phút xe máy",
            transportHint = "Từ Chian 2 (8,2 km từ Chian 1)",
            summary = "Cảnh sắc đồng lúa vàng ven sông và chùa cổ Bích Động ẩn mình trong sườn núi.",
        ),
        NearbyAttraction(
            id = "bai_dinh",
            name = "Chùa Bái Đính",
            distanceKm = "13,1 km",
            travelTime = "22 phút ô tô",
            transportHint = "Đặt xe riêng tại Chian",
            summary = "Quần thể chùa lớn nổi tiếng với hành lang La Hán và bảo tháp ngắm toàn cảnh vùng núi Ninh Bình.",
        ),
    )

    val addOnServices: List<AddOnService> = listOf(
        AddOnService(
            id = "motorbike",
            title = "Cho thuê xe máy (Xe ga / Xe số)",
            description = "Dịch vụ cho thuê xe máy các loại theo yêu cầu tại Chian 1 & 2.",
            priceVnd = 150_000L,
            unitLabel = "/ ngày",
        ),
        AddOnService(
            id = "laundry",
            title = "Dịch vụ giặt là (Giặt khô, là phẳng)",
            description = "Máy móc hiện đại, trả đồ sạch thơm nhanh chóng.",
            priceVnd = 60_000L,
            unitLabel = "/ lượt",
        ),
        AddOnService(
            id = "vip_party",
            title = "Tổ chức đêm tiệc VIP Private bên hồ bơi",
            description = "Không gian nghỉ ngơi riêng tư, decor ánh đèn hồ bơi sang trọng.",
            priceVnd = 1_500_000L,
            unitLabel = "/ gói",
        ),
        AddOnService(
            id = "tour_trangan",
            title = "Book tour & vé tham quan",
            description = "Đặt tour du lịch Ninh Bình, mua vé thuyền Tràng An – Hang Múa.",
            priceVnd = 450_000L,
            unitLabel = "/ khách",
        ),
    )

    val policies: List<PolicyFaq> = listOf(
        PolicyFaq(
            id = "deposit",
            question = "Quy định đặt cọc & xác minh phòng tại Chian Homes?",
            answer = "Chian Homestay chỉ nhận đặt cọc qua Zalo hotline (+84 973 030 110) hoặc đặt trực tiếp trên Website www.chianhomes.com. Quý khách có thể Video Call với nhân viên trước khi đặt phòng.",
        ),
        PolicyFaq(
            id = "checkin",
            question = "Giờ nhận phòng (Check-in) và trả phòng (Check-out)?",
            answer = "Giờ nhận phòng từ 14:00 và trả phòng trước 12:00 trưa. Quý khách đến sớm có thể gửi hành lý tại quầy lễ tân và thư giãn tại hồ bơi hoặc Chian 2 Cafe.",
        ),
        PolicyFaq(
            id = "services",
            question = "Chian Homes có những dịch vụ hỗ trợ nào?",
            answer = "Homestay cung cấp đầy đủ: Tổ chức đêm tiệc VIP Private bên hồ bơi, cho thuê xe máy (xe ga/xe số), giặt khô là phẳng và đặt tour / vé tham quan các danh thắng Ninh Bình.",
        ),
        PolicyFaq(
            id = "chian2",
            question = "Chian 2 Mua Cave có gì đặc biệt?",
            answer = "Chian 2 cách khu du lịch Hang Múa 100m, nằm sát sông Sào Khê. Gồm mô hình Cafe & Beer Garden, bể cá Koi thủy sinh tự nhiên, bãi cát trắng, sân khấu đốt lửa trại và 8 cabin ngủ Dorm riêng tư.",
        ),
    )

    fun formatVnd(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return "${formatter.format(amount)} đ"
    }
}
