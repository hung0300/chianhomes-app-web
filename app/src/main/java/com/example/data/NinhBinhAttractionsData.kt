package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class SpotCategory {
    HERITAGE,
    NATURE,
    SPIRITUAL,
    CHECKIN,
    ;

    fun label(isEn: Boolean): String = when (this) {
        HERITAGE -> if (isEn) "Heritage" else "Di sản"
        NATURE -> if (isEn) "Nature" else "Sinh thái"
        SPIRITUAL -> if (isEn) "Spiritual" else "Tâm linh"
        CHECKIN -> if (isEn) "Night & Views" else "Check-in"
    }
}

enum class NinhBinhOrigin(
    val shortVi: String,
    val shortEn: String,
    val lat: Double,
    val lng: Double,
) {
    CHIAN_1("Chian 1 (Đinh Điền)", "Chian 1 (Center)", 20.2665, 105.9619),
    CHIAN_2("Chian 2 (Hang Múa)", "Chian 2 (Mua Cave)", 20.2314, 105.9372),
    CHIAN_HOTEL("Chian Hotel (75 Trịnh Tú)", "Chian Hotel (Soon)", 20.2732, 105.9641),
}

data class NinhBinhSpot(
    val id: String,
    val nameVi: String,
    val nameEn: String,
    val category: SpotCategory,
    val ticketVi: String,
    val ticketEn: String,
    val ticketDetailVi: String,
    val ticketDetailEn: String,
    val isFreeEntry: Boolean,
    val descriptionVi: String,
    val descriptionEn: String,
    val openHoursVi: String,
    val openHoursEn: String,
    val lat: Double,
    val lng: Double,
    val roadKmChian1: Double,
    val roadKmChian2: Double,
    val photoSource: String,
    @DrawableRes val imageRes: Int,
) {
    val roadKmChianHotel: Double
        get() = ((NinhBinhAttractionsData.haversineKm(
            NinhBinhOrigin.CHIAN_HOTEL.lat,
            NinhBinhOrigin.CHIAN_HOTEL.lng,
            lat,
            lng,
        ) * 1.28) * 10.0).roundToInt() / 10.0

    fun distanceFrom(origin: NinhBinhOrigin): Double = when (origin) {
        NinhBinhOrigin.CHIAN_1 -> roadKmChian1
        NinhBinhOrigin.CHIAN_2 -> roadKmChian2
        NinhBinhOrigin.CHIAN_HOTEL -> roadKmChianHotel
    }

    fun minutesEstimate(km: Double): Int = when {
        km <= 0.4 -> 2
        km <= 3.0 -> (km * 3.0).roundToInt().coerceAtLeast(3)
        else -> (km * 1.9).roundToInt().coerceAtLeast(5)
    }

    fun googleMapsDirectionsUrl(origin: NinhBinhOrigin): String =
        "https://www.google.com/maps/dir/?api=1&origin=${origin.lat},${origin.lng}&destination=$lat,$lng&travelmode=driving"

    fun googleMapsEmbedUrl(origin: NinhBinhOrigin): String =
        "https://maps.google.com/maps?saddr=${origin.lat},${origin.lng}&daddr=$lat,$lng&z=12&output=embed"
}

object NinhBinhAttractionsData {
    // Verified branch anchor coordinates (OpenStreetMap Nominatim)
    const val CHIAN_1_LAT = 20.2665
    const val CHIAN_1_LNG = 105.9619

    const val CHIAN_2_LAT = 20.2314
    const val CHIAN_2_LNG = 105.9372

    const val CHIAN_HOTEL_LAT = 20.2732
    const val CHIAN_HOTEL_LNG = 105.9641

    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    val spots: List<NinhBinhSpot> = listOf(
        NinhBinhSpot(
            id = "hang_mua",
            nameVi = "Hang Múa (Đỉnh Ngọa Long)",
            nameEn = "Mua Cave (Lying Dragon Peak)",
            category = SpotCategory.CHECKIN,
            ticketVi = "150.000đ / người",
            ticketEn = "150,000 VND / guest",
            ticketDetailVi = "Áp dụng người lớn & trẻ >1m • Dưới 1m miễn phí",
            ticketDetailEn = "Adults & kids >1m • Under 1m free",
            isFreeEntry = false,
            descriptionVi = "486 bậc đá dẫn lên đỉnh núi Ngọa Long ngắm trọn sông Ngô Đồng và thung lũng Tam Cốc tuyệt đẹp. Ngay cạnh Chian 2!",
            descriptionEn = "486 stone steps lead to sweeping dragon-ridge views over Tam Coc's river and karst peaks. Right beside Chian 2!",
            openHoursVi = "06:00 – 19:00",
            openHoursEn = "06:00 – 19:00",
            lat = 20.2310,
            lng = 105.9378,
            roadKmChian1 = 6.0,
            roadKmChian2 = 0.1,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_hang_mua,
        ),
        NinhBinhSpot(
            id = "pho_co_hoa_lu",
            nameVi = "Phố cổ Hoa Lư (Hồ Kỳ Lân – Trung tâm)",
            nameEn = "Hoa Lu Old Town (Ky Lan Lake)",
            category = SpotCategory.CHECKIN,
            ticketVi = "Miễn phí vào cổng",
            ticketEn = "Free entry",
            ticketDetailVi = "Thuyền hồ Kỳ Lân: 100.000đ – 150.000đ / lượt",
            ticketDetailEn = "Lantern boat ride: 100,000 – 150,000 VND",
            isFreeEntry = true,
            descriptionVi = "Phố đi bộ lung linh đèn lồng về đêm cạnh hồ Kỳ Lân, tái hiện không gian cổ kính thế kỷ X và ẩm thực đặc sản Ninh Bình.",
            descriptionEn = "Lantern-lit evening promenade by Ky Lan Lake with street food, folk shows, and night boat rides.",
            openHoursVi = "Cả ngày • Đẹp nhất 18:30 – 22:00",
            openHoursEn = "All day • Best 18:30 – 22:00",
            lat = 20.2628,
            lng = 105.9655,
            roadKmChian1 = 0.7,
            roadKmChian2 = 5.9,
            photoSource = "Lữ hành Việt Nam",
            imageRes = R.drawable.nb_pho_co_hoa_lu,
        ),
        NinhBinhSpot(
            id = "trang_an",
            nameVi = "Khu du lịch sinh thái Tràng An",
            nameEn = "Trang An Scenic Landscape (UNESCO)",
            category = SpotCategory.HERITAGE,
            ticketVi = "300.000đ / người lớn",
            ticketEn = "300,000 VND / adult",
            ticketDetailVi = "Trẻ em 1m–1,3m: 150.000đ • Dưới 1m miễn phí (đã gồm đò)",
            ticketDetailEn = "Kids 1–1.3m: 150,000 VND • Under 1m free (boat included)",
            isFreeEntry = false,
            descriptionVi = "Di sản kép Thế giới UNESCO với hành trình thuyền chèo tay xuyên hang động kỳ ảo, mặt nước trong vắt và phim trường Kong.",
            descriptionEn = "UNESCO mixed heritage site with rowboat journeys gliding through limestone caves and emerald rivers.",
            openHoursVi = "07:00 – 17:00",
            openHoursEn = "07:00 – 17:00",
            lat = 20.2567,
            lng = 105.8964,
            roadKmChian1 = 8.9,
            roadKmChian2 = 6.5,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_trang_an,
        ),
        NinhBinhSpot(
            id = "tam_coc",
            nameVi = "Tam Cốc (Bến thuyền Ngô Đồng)",
            nameEn = "Tam Coc River Boat Route",
            category = SpotCategory.HERITAGE,
            ticketVi = "250.000đ / người lớn",
            ticketEn = "250,000 VND / adult",
            ticketDetailVi = "Trẻ 1–1,3m: 120.000đ • Trọn gói xe điện: 350.000đ",
            ticketDetailEn = "Kids 1–1.3m: 120k • Combo w/ electric cart: 350k",
            isFreeEntry = false,
            descriptionVi = "Mệnh danh 'Vịnh Hạ Long trên cạn', đẹp nhất mùa lúa chín tháng 5–6 dọc sông Ngô Đồng xuyên ba hang đá. Kết hợp ghé Đền Thái Vi (Hành cung Vũ Lâm) ngay trong khu vực!",
            descriptionEn = "Iconic river boat glide through golden rice paddies (best May–June) and three natural caves — easily paired with Thai Vi Temple right inside the valley.",
            openHoursVi = "07:00 – 17:30",
            openHoursEn = "07:00 – 17:30",
            lat = 20.2177,
            lng = 105.9295,
            roadKmChian1 = 8.2,
            roadKmChian2 = 2.2,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_tam_coc,
        ),
        NinhBinhSpot(
            id = "bich_dong",
            nameVi = "Chùa Bích Động",
            nameEn = "Bich Dong Cave Pagoda",
            category = SpotCategory.SPIRITUAL,
            ticketVi = "Miễn phí vào cổng",
            ticketEn = "Free entry",
            ticketDetailVi = "Chỉ mất phí gửi xe ~10.000đ – 20.000đ",
            ticketDetailEn = "Small parking fee ~10k – 20k VND",
            isFreeEntry = true,
            descriptionVi = "Ngôi chùa cổ ba tầng (Hạ – Trung – Thượng) nép mình trong vách đá vôi rêu phong sau cầu đá và đầm sen yên bình.",
            descriptionEn = "Three-tier historic pagoda nestled into mossy limestone cliffs behind a stone bridge and lotus pond.",
            openHoursVi = "07:30 – 18:00",
            openHoursEn = "07:30 – 18:00",
            lat = 20.2185,
            lng = 105.9160,
            roadKmChian1 = 9.2,
            roadKmChian2 = 3.4,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_bich_dong,
        ),
        NinhBinhSpot(
            id = "co_do_hoa_lu",
            nameVi = "Di tích Cố đô Hoa Lư (Trường Yên)",
            nameEn = "Hoa Lu Ancient Capital (Truong Yen)",
            category = SpotCategory.HERITAGE,
            ticketVi = "20.000đ / người lớn",
            ticketEn = "20,000 VND / adult",
            ticketDetailVi = "Trẻ 6–15 tuổi & >60 tuổi: 10.000đ • Dưới 6 tuổi miễn phí",
            ticketDetailEn = "Kids 6–15 & seniors: 10k • Under 6 free",
            isFreeEntry = false,
            descriptionVi = "Kinh đô đầu tiên của nước Đại Cồ Việt thế kỷ X, nổi bật Đền Vua Đinh, Đền Vua Lê, Sập Long Sàng đá và Cột kinh Nhất Trụ.",
            descriptionEn = "Vietnam's 10th-century imperial capital with King Dinh & King Le temples and sacred stone treasures.",
            openHoursVi = "07:00 – 17:00",
            openHoursEn = "07:00 – 17:00",
            lat = 20.2835,
            lng = 105.8996,
            roadKmChian1 = 8.7,
            roadKmChian2 = 9.0,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_hoa_lu,
        ),
        NinhBinhSpot(
            id = "am_tien",
            nameVi = "Động Am Tiên (Tuyệt Tình Cốc)",
            nameEn = "Am Tien Cave (Emerald Lagoon)",
            category = SpotCategory.CHECKIN,
            ticketVi = "100.000đ / người lớn",
            ticketEn = "100,000 VND / adult",
            ticketDetailVi = "Trẻ em dưới 1,3m: 30.000đ",
            ticketDetailEn = "Children under 1.3m: 30,000 VND",
            isFreeEntry = false,
            descriptionVi = "Hồ nước xanh ngọc bao bọc bởi vách đá dựng đứng gần thành Hoa Lư xưa — khung cảnh tĩnh lặng như chốn bồng lai.",
            descriptionEn = "A serene emerald lagoon encircled by vertical karst cliffs near ancient Hoa Lu's east rampart.",
            openHoursVi = "07:30 – 17:30",
            openHoursEn = "07:30 – 17:30",
            lat = 20.2815,
            lng = 105.9114,
            roadKmChian1 = 7.1,
            roadKmChian2 = 7.9,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_am_tien,
        ),
        NinhBinhSpot(
            id = "thung_nham",
            nameVi = "Khu sinh thái Thung Nham (Vườn chim)",
            nameEn = "Thung Nham Bird Park",
            category = SpotCategory.NATURE,
            ticketVi = "250.000đ / người lớn",
            ticketEn = "250,000 VND / adult",
            ticketDetailVi = "Trẻ 1–1,3m: 150.000đ • Xe điện nội khu: 40.000đ",
            ticketDetailEn = "Kids 1–1.3m: 150k • Electric cart: 40k VND",
            isFreeEntry = false,
            descriptionVi = "Đã bao gồm thuyền thăm Vườn Chim, Hang Bụt và Động Vái Giời. Tuyệt đẹp lúc 16:30–17:30 khi hàng nghìn cánh chim về tổ.",
            descriptionEn = "Includes boat tour to the bird sanctuary, But Cave, and orchards — magical around sunset.",
            openHoursVi = "07:00 – 18:00",
            openHoursEn = "07:00 – 18:00",
            lat = 20.2204,
            lng = 105.8926,
            roadKmChian1 = 11.3,
            roadKmChian2 = 6.2,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_thung_nham,
        ),
        NinhBinhSpot(
            id = "bai_dinh",
            nameVi = "Chùa Bái Đính",
            nameEn = "Bai Dinh Pagoda Complex",
            category = SpotCategory.SPIRITUAL,
            ticketVi = "Miễn phí vào cổng",
            ticketEn = "Free gate entry",
            ticketDetailVi = "Xe điện khứ hồi: ~150.000đ • Bảo tháp: 50.000đ",
            ticketDetailEn = "Shuttle cart: ~150k • Stupa tower: 50k VND",
            isFreeEntry = true,
            descriptionVi = "Quần thể chùa lớn bậc nhất Đông Nam Á với hành lang La Hán 500 vị, Bảo tháp 13 tầng và tượng Phật bằng đồng đồ sộ.",
            descriptionEn = "Southeast Asia's vast pagoda complex featuring 500 Arhat statues and a towering 13-story stupa.",
            openHoursVi = "06:00 – 21:00",
            openHoursEn = "06:00 – 21:00",
            lat = 20.2728,
            lng = 105.8640,
            roadKmChian1 = 13.1,
            roadKmChian2 = 11.4,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_bai_dinh,
        ),
        NinhBinhSpot(
            id = "van_long",
            nameVi = "Đầm Vân Long",
            nameEn = "Van Long Wetland Reserve",
            category = SpotCategory.NATURE,
            ticketVi = "20.000đ + đò 60.000đ",
            ticketEn = "20k + 60k VND boat",
            ticketDetailVi = "Vé thắng cảnh 20.000đ/người • Đò 60.000đ/chuyến • Dưới 1,2m miễn phí",
            ticketDetailEn = "Entry 20k/guest • Rowboat 60k/trip • Under 1.2m free",
            isFreeEntry = false,
            descriptionVi = "Khu bảo tồn đất ngập nước lớn nhất đồng bằng Bắc Bộ, mặt nước phẳng như gương và nơi sinh sống của voọc mông trắng quý hiếm.",
            descriptionEn = "Tranquil mirror-like wetland reserve home to the rare Delacour's langur with minimal crowds.",
            openHoursVi = "07:00 – 17:00",
            openHoursEn = "07:00 – 17:00",
            lat = 20.3720,
            lng = 105.8750,
            roadKmChian1 = 19.0,
            roadKmChian2 = 21.7,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_van_long,
        ),
        NinhBinhSpot(
            id = "dong_chuong",
            nameVi = "Hồ Đồng Chương (Đồi thông)",
            nameEn = "Dong Chuong Pine Lake",
            category = SpotCategory.NATURE,
            ticketVi = "~200.000đ – 250.000đ",
            ticketEn = "~200k – 250k VND",
            ticketDetailVi = "Gói tham quan xe đạp/điện nội khu • Gói camping/BBQ tính riêng",
            ticketDetailEn = "Includes park shuttle/bike • Camping & BBQ separate",
            isFreeEntry = false,
            descriptionVi = "Hồ nước trong xanh bao quanh bởi đồi thông mát rượi như 'Đà Lạt thu nhỏ' giữa lòng Nho Quan, thích hợp picnic & chèo Kayak.",
            descriptionEn = "Cool pine-forested lakeside retreat often dubbed Ninh Binh's mini Da Lat, great for picnics.",
            openHoursVi = "07:00 – 18:00",
            openHoursEn = "07:00 – 18:00",
            lat = 20.2293,
            lng = 105.7979,
            roadKmChian1 = 22.5,
            roadKmChian2 = 18.6,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_dong_chuong,
        ),
        NinhBinhSpot(
            id = "cuc_phuong",
            nameVi = "Vườn Quốc gia Cúc Phương",
            nameEn = "Cuc Phuong National Park",
            category = SpotCategory.NATURE,
            ticketVi = "60.000đ / người lớn",
            ticketEn = "60,000 VND / adult",
            ticketDetailVi = "HSSV: 20.000đ • Trẻ em dưới 1,2m miễn phí",
            ticketDetailEn = "Students: 20,000 VND • Under 1.2m free",
            isFreeEntry = false,
            descriptionVi = "Vườn quốc gia đầu tiên của Việt Nam với cây chò ngàn năm, Động Người Xưa và mùa bướm trắng rực rỡ tháng 4–5.",
            descriptionEn = "Vietnam's oldest national park featuring thousand-year trees, ancient caves, and April–May butterflies.",
            openHoursVi = "07:00 – 18:00",
            openHoursEn = "07:00 – 18:00",
            lat = 20.3163,
            lng = 105.6177,
            roadKmChian1 = 46.5,
            roadKmChian2 = 44.3,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_cuc_phuong,
        ),
        NinhBinhSpot(
            id = "phat_diem",
            nameVi = "Nhà thờ đá Phát Diệm",
            nameEn = "Phat Diem Stone Cathedral",
            category = SpotCategory.SPIRITUAL,
            ticketVi = "Miễn phí tham quan",
            ticketEn = "Free entry",
            ticketDetailVi = "Mở cửa đón khách tự do, giữ trang phục lịch sự",
            ticketDetailEn = "Open daily • Modest attire appreciated",
            isFreeEntry = true,
            descriptionVi = "Kiệt tác kiến trúc đá – gỗ lim độc đáo giao thoa phong cách nhà thờ phương Tây và đình chùa Á Đông xây dựng cuối thế kỷ XIX.",
            descriptionEn = "Architectural masterpiece fusing Gothic stone masonry with traditional Vietnamese curved timber roofs.",
            openHoursVi = "07:00 – 18:00",
            openHoursEn = "07:00 – 18:00",
            lat = 20.0934,
            lng = 106.0789,
            roadKmChian1 = 29.2,
            roadKmChian2 = 27.3,
            photoSource = "Wikimedia Commons",
            imageRes = R.drawable.nb_phat_diem,
        ),
    )
}
