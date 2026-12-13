package com.example.model

import androidx.annotation.DrawableRes
import com.example.R
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.sqrt

enum class TaxiTier(
    val level: Int,
    val displayName: String,
    val badgeColorHex: Long
) {
    ECONOM(1, "Ekonom", 0xFF94A3B8),
    ECONOM_PLUS(2, "Ekonom+ Hibrid", 0xFF10B981),
    COMFORT(3, "Komfort", 0xFF38BDF8),
    COMFORT_PLUS(4, "Komfort+ PHEV", 0xFF818CF8),
    BUSINESS(5, "Biznes", 0xFFF59E0B),
    VIP(6, "Premium VIP", 0xFFFFB830)
}

enum class VehicleStatus(val label: String) {
    IDLE("XƏTDƏ (BOŞ)"),
    EN_ROUTE("SİFARİŞDƏ"),
    MAINTENANCE("SERVİSDƏ"),
    BREAKDOWN("XARAB OLUB")
}

enum class DriverTier(
    val label: String,
    val delayChancePct: Int,
    val fleeIfIndebtedPct: Int,
    val wearMultiplier: Float
) {
    RISKY("Riskli (Aşağı)", 42, 48, 1.35f),
    STANDARD("Orta Səviyyə", 16, 18, 1.00f),
    PRO("Peşəkar (Etibarlı)", 3, 2, 0.72f)
}

enum class DriverStatus(val label: String) {
    ACTIVE("İŞDƏ"),
    DEBT_DELAY("BORCLU / GECİKDİRİR"),
    FLED("QAÇIB (ZƏNG ÇATMIR)")
}

data class TaxiModelSpec(
    val id: String,
    val modelName: String,
    val tier: TaxiTier,
    val minOrderTier: Int,
    val priceAzn: Long,
    val dailyPlanAzn: Long,
    val fuelCostPerKm: Double,
    val fareMultiplier: Double,
    val avgSpeedKmH: Int,
    val reliabilityScore: Int,
    val fuelLabel: String,
    @DrawableRes val imageRes: Int,
    val description: String
)

data class CityZone(
    val id: String,
    val name: String,
    val district: String,
    val mapX: Float,
    val mapY: Float,
    val unlockCostAzn: Long,
    val baseOfficeIncomePerDay: Long,
    val demandMultiplier: Double,
    val description: String
)

data class RoadLink(
    val fromId: String,
    val toId: String,
    val distanceKm: Int
)

data class DriverCandidate(
    val id: String,
    val fullName: String,
    val rating: Int,
    val drivingSkillPct: Int,
    val driverTier: DriverTier,
    val dailySalaryAzn: Long,
    val hireFeeAzn: Long,
    val specialty: String
)

data class SparePartSpec(
    val id: String,
    val name: String,
    val categoryLabel: String,
    val priceAzn: Long,
    val effectSummary: String,
    val description: String
)

data class TrafficViolationSpec(
    val title: String,
    val minFineAzn: Long,
    val maxFineAzn: Long
)

data class BankLoanOffer(
    val id: String,
    val title: String,
    val amountAzn: Long,
    val dailyInstallmentAzn: Long,
    val description: String
)

data class RideTemplate(
    val title: String,
    val passengerType: String,
    val minTierLevel: Int,
    val baseFareAzn: Double,
    val ratePerKm: Double,
    val isRegionalTour: Boolean = false
)

data class RegionalTourRoute(
    val destName: String,
    val distanceKm: Int,
    val durationSeconds: Int,
    val baseFareAzn: Long,
    val minTierLevel: Int,
    val title: String
)

data class WeatherSurgeState(
    val id: String,
    val title: String,
    val subtitle: String,
    val fareMultiplier: Double,
    val speedMultiplier: Double
)

data class RoadDilemmaEvent(
    val id: String,
    val title: String,
    val description: String,
    val optionATitle: String,
    val optionASubtitle: String,
    val optionADeltaAzn: Long,
    val optionADeltaCondition: Int,
    val optionADeltaReputation: Int,
    val optionBTitle: String,
    val optionBSubtitle: String,
    val optionBDeltaAzn: Long,
    val optionBDeltaCondition: Int,
    val optionBDeltaReputation: Int
)

data class RivalTaxiCompany(
    val name: String,
    val netWorthAzn: Long,
    val fleetSize: Int,
    val completedRides: Int
)

object GameCatalog {

    val taxiCatalog: List<TaxiModelSpec> = listOf(
        TaxiModelSpec(
            id = "cobalt",
            modelName = "Chevrolet Cobalt",
            tier = TaxiTier.ECONOM,
            minOrderTier = 1,
            priceAzn = 16_500L,
            dailyPlanAzn = 36L,
            fuelCostPerKm = 0.14,
            fareMultiplier = 1.00,
            avgSpeedKmH = 46,
            reliabilityScore = 62,
            fuelLabel = "1.5L Benzin",
            imageRes = R.drawable.img_car_cobalt_1797150576004,
            description = "Ucuz başlanğıc maşını. Vaxtında təmir olunmasa yolda xarab olma riski yüksəkdir."
        ),
        TaxiModelSpec(
            id = "prius_20",
            modelName = "Toyota Prius (20 Kuza)",
            tier = TaxiTier.ECONOM_PLUS,
            minOrderTier = 2,
            priceAzn = 17_800L,
            dailyPlanAzn = 42L,
            fuelCostPerKm = 0.07,
            fareMultiplier = 1.14,
            avgSpeedKmH = 48,
            reliabilityScore = 76,
            fuelLabel = "1.5L Hibrid",
            imageRes = R.drawable.img_car_prius20_1797150575279,
            description = "Əfsanəvi hibrid yanacaq xərcini yarıya endirir, amma köhnə batareyaya baxım lazımdır."
        ),
        TaxiModelSpec(
            id = "prius_30",
            modelName = "Toyota Prius (30 Kuza)",
            tier = TaxiTier.COMFORT,
            minOrderTier = 3,
            priceAzn = 23_500L,
            dailyPlanAzn = 52L,
            fuelCostPerKm = 0.06,
            fareMultiplier = 1.32,
            avgSpeedKmH = 51,
            reliabilityScore = 84,
            fuelLabel = "1.8L Hibrid",
            imageRes = R.drawable.img_car_prius30_1797150577853,
            description = "Komfort sinfi sifarişləri açır, daha dözümlü və səssizdir."
        ),
        TaxiModelSpec(
            id = "changan_a05",
            modelName = "Changan A05",
            tier = TaxiTier.COMFORT_PLUS,
            minOrderTier = 4,
            priceAzn = 29_800L,
            dailyPlanAzn = 64L,
            fuelCostPerKm = 0.04,
            fareMultiplier = 1.52,
            avgSpeedKmH = 55,
            reliabilityScore = 90,
            fuelLabel = "Plug-in Hibrid",
            imageRes = R.drawable.img_car_changan_a05_1797150575121,
            description = "Müasir Plug-in Hibrid — minimal enerji sərfiyyatı və Komfort+ sifarişləri."
        ),
        TaxiModelSpec(
            id = "byd_destroyer",
            modelName = "BYD Destroyer 05",
            tier = TaxiTier.COMFORT_PLUS,
            minOrderTier = 4,
            priceAzn = 34_500L,
            dailyPlanAzn = 72L,
            fuelCostPerKm = 0.03,
            fareMultiplier = 1.72,
            avgSpeedKmH = 58,
            reliabilityScore = 93,
            fuelLabel = "DM-i Hibrid",
            imageRes = R.drawable.img_car_byd_destroyer_1797150590830,
            description = "BYD DM-i texnologiyası ilə ultra-qənaətcil yürüş və yüksək etibarlılıq."
        ),
        TaxiModelSpec(
            id = "changan_q05",
            modelName = "Changan Q05",
            tier = TaxiTier.BUSINESS,
            minOrderTier = 5,
            priceAzn = 41_900L,
            dailyPlanAzn = 85L,
            fuelCostPerKm = 0.05,
            fareMultiplier = 2.08,
            avgSpeedKmH = 60,
            reliabilityScore = 94,
            fuelLabel = "PHEV Krossover",
            imageRes = R.drawable.img_car_changan_q05_1797150591461,
            description = "Biznes sinfi SUV! Qəbələ, Quba və Hava Limanı Biznes turlarını açır."
        ),
        TaxiModelSpec(
            id = "changan_q07",
            modelName = "Changan Q07",
            tier = TaxiTier.VIP,
            minOrderTier = 6,
            priceAzn = 56_500L,
            dailyPlanAzn = 110L,
            fuelCostPerKm = 0.05,
            fareMultiplier = 2.65,
            avgSpeedKmH = 64,
            reliabilityScore = 97,
            fuelLabel = "Premium PHEV SUV",
            imageRes = R.drawable.img_car_changan_q07_1797150592412,
            description = "Parkın flaqmanı! VIP turist transferləri və maksimum gəlir."
        )
    )

    val modelById: Map<String, TaxiModelSpec> = taxiCatalog.associateBy { it.id }

    val sparePartsCatalog: List<SparePartSpec> = listOf(
        SparePartSpec(
            id = "oil_kit",
            name = "Motor Yağı & Filtr Dəsti",
            categoryLabel = "Mühərrik Baxımı",
            priceAzn = 32L,
            effectSummary = "Yağ/Təkər 100%",
            description = "Anbardan istifadə etdikdə maşının yağ və filtr sağlamlığını dərhal 100% edir."
        ),
        SparePartSpec(
            id = "tire_kit",
            name = "4 Fəsil Təkər & Asqı Dəsti",
            categoryLabel = "Şassi & Təkər",
            priceAzn = 85L,
            effectSummary = "+30% Vəziyyət / Xarabı açır",
            description = "Təkər partlaması və asqı nasazlığını düzəldir, texniki vəziyyəti +30% artırır."
        ),
        SparePartSpec(
            id = "engine_kit",
            name = "Mühərrik & Soyutma Dəsti",
            categoryLabel = "Ağır Təmir",
            priceAzn = 140L,
            effectSummary = "+50% Vəziyyət / Xəttə qaytarır",
            description = "Yolda qalan və ya 2-ci əl xarab maşını evakuator çağırmadan işə salır."
        ),
        SparePartSpec(
            id = "hybrid_battery",
            name = "Hibrid Batareya Modulu",
            categoryLabel = "Elektronika",
            priceAzn = 210L,
            effectSummary = "+65% Vəziyyət + 25% Yağ",
            description = "Prius, Changan və BYD modellərinin yüksək gərginlikli batareyasını yeniləyir."
        ),
        SparePartSpec(
            id = "gps_dvr",
            name = "GPS & Anti-Radar DVR",
            categoryLabel = "Avadanlıq",
            priceAzn = 165L,
            effectSummary = "Cərimə riski -55%",
            description = "Maşına quraşdırılır. Avtobus zolağı və radar cərimələrinin qarşısını almağa kömək edir."
        ),
        SparePartSpec(
            id = "wash_kit",
            name = "Salon Deteylinq Kimyası",
            categoryLabel = "Təmizlik",
            priceAzn = 18L,
            effectSummary = "Təmizlik 100%",
            description = "Maşını avtoyumaya aparmadan anbar dəsti ilə 100% təmizləyir."
        )
    )

    val partById: Map<String, SparePartSpec> = sparePartsCatalog.associateBy { it.id }

    val trafficViolations: List<TrafficViolationSpec> = listOf(
        TrafficViolationSpec("Avtobus zolağına daxil olma", 40L, 100L),
        TrafficViolationSpec("Dayanma-durma qaydalarının pozulması", 20L, 40L),
        TrafficViolationSpec("Sürət həddini aşma (Radar)", 50L, 150L),
        TrafficViolationSpec("Qırmızı işıqdan keçmə", 80L, 100L),
        TrafficViolationSpec("Piyada keçidinə yol verməmə", 50L, 60L)
    )

    val bankLoanOffers: List<BankLoanOffer> = listOf(
        BankLoanOffer(
            id = "loan_small",
            title = "Kiçik Sahibkar Krediti",
            amountAzn = 3_000L,
            dailyInstallmentAzn = 260L,
            description = "Ehtiyat hissələri, cərimə ödənişi və sürücü qəbulu üçün sürətli dəstək."
        ),
        BankLoanOffer(
            id = "loan_fleet",
            title = "Avtopark Genişləndirmə",
            amountAzn = 8_000L,
            dailyInstallmentAzn = 680L,
            description = "2-ci əl maşın alışı və ya yeni ofis açılışı üçün orta həcmli kredit."
        ),
        BankLoanOffer(
            id = "loan_corp",
            title = "Böyük Korporativ Kredit",
            amountAzn = 18_000L,
            dailyInstallmentAzn = 1_450L,
            description = "Yeni Prius / Changan / BYD almaq üçün yüksək kredit. Ödənilməsə maşın müsadirə olunur!"
        )
    )

    val zones: List<CityZone> = listOf(
        CityZone("28may", "28 May / Mərkəz", "Nəsimi", 0.44f, 0.54f, 0L, 65L, 1.25, "Əsas metro və iş mərkəzi — gün boyu yüksək sifariş axını"),
        CityZone("icherisheher", "İçərişəhər / Sahil", "Səbail", 0.36f, 0.68f, 3_500L, 85L, 1.35, "Turistlər, biznes mərkəzləri və Bulvar transferləri"),
        CityZone("narimanov", "Nərimanov", "Nərimanov", 0.50f, 0.40f, 0L, 60L, 1.20, "Aktiv biznes, restoran və tələbə zonası"),
        CityZone("ganclik", "Gənclik", "Nərimanov", 0.42f, 0.36f, 4_200L, 75L, 1.22, "Ticarət mərkəzi və stadion ətrafı sıx sifarişlər"),
        CityZone("yasamal", "Yasamal / Elmlər", "Yasamal", 0.25f, 0.56f, 0L, 55L, 1.15, "Yaşayış kompleksləri və universitetlər zonası"),
        CityZone("xatai", "Xətai / Ağ Şəhər", "Xətai", 0.57f, 0.58f, 0L, 70L, 1.28, "Ağ Şəhər biznes plazaları və Komfort+ müştərilər"),
        CityZone("bileceri", "Biləcəri / Avtovağzal", "Binəqədi", 0.20f, 0.28f, 5_500L, 90L, 1.18, "Beynəlxalq Avtovağzal və şimal çıxış qapısı"),
        CityZone("koroglu", "Koroğlu Qovşağı", "Nizami", 0.64f, 0.41f, 6_500L, 95L, 1.25, "Şəhərətrafı kəndlər və aeroport magistral qovşağı"),
        CityZone("ahmadli", "Əhmədli / Həzi Aslanov", "Xətai", 0.72f, 0.56f, 5_800L, 85L, 1.20, "Sıx əhalili şərq yaşayış massivi"),
        CityZone("airport", "Heydər Əliyev Hava Limanı", "Xəzər", 0.87f, 0.46f, 14_000L, 160L, 1.65, "Biznes və VIP turist transferlərinin qızıl nöqtəsi"),
        CityZone("sumqayit", "Sumqayıt Mərkəz", "Sumqayıt", 0.14f, 0.14f, 11_000L, 130L, 1.40, "Bakı–Sumqayıt arası uzun məsafəli gəlirli reyslər")
    )

    val zoneMap: Map<String, CityZone> = zones.associateBy { it.id }
    val starterZones: List<CityZone> = listOf("28may", "narimanov", "yasamal", "xatai").mapNotNull { zoneMap[it] }

    val roadLinks: List<RoadLink> = listOf(
        RoadLink("sumqayit", "bileceri", 26),
        RoadLink("bileceri", "yasamal", 9),
        RoadLink("bileceri", "ganclik", 8),
        RoadLink("yasamal", "icherisheher", 6),
        RoadLink("yasamal", "28may", 5),
        RoadLink("icherisheher", "28may", 3),
        RoadLink("28may", "ganclik", 4),
        RoadLink("28may", "xatai", 4),
        RoadLink("ganclik", "narimanov", 3),
        RoadLink("narimanov", "koroglu", 7),
        RoadLink("xatai", "ahmadli", 7),
        RoadLink("koroglu", "ahmadli", 6),
        RoadLink("koroglu", "airport", 15),
        RoadLink("ahmadli", "airport", 18)
    )

    fun distanceBetween(fromId: String, toId: String): Int {
        if (fromId == toId) return 3
        val direct = roadLinks.firstOrNull {
            (it.fromId == fromId && it.toId == toId) || (it.fromId == toId && it.toId == fromId)
        }
        if (direct != null) return direct.distanceKm
        val a = zoneMap[fromId] ?: return 12
        val b = zoneMap[toId] ?: return 12
        val dx = (a.mapX - b.mapX) * 42f
        val dy = (a.mapY - b.mapY) * 34f
        return sqrt((dx * dx + dy * dy).toDouble()).toInt().coerceIn(4, 42)
    }

    val rideTemplates: List<RideTemplate> = listOf(
        RideTemplate("Ofisə Gündəlik Gediş", "Standart sərnişin", 1, 2.5, 0.70),
        RideTemplate("Market & Bağlama Gedişi", "Şəhərdaxili", 1, 2.2, 0.65),
        RideTemplate("Universitet Sifarişi", "Tələbə", 1, 2.0, 0.62),
        RideTemplate("Ekonom+ Hibrid Çatdırılma", "Sürətli gediş", 2, 3.0, 0.78),
        RideTemplate("Ailəvi Gəzinti", "Komfort tələbi", 3, 3.8, 0.92),
        RideTemplate("Ağ Şəhər İş Görüşü", "Komfort sərnişin", 3, 4.2, 0.98),
        RideTemplate("Səssiz PHEV Transfer", "Komfort+ sərnişin", 4, 5.2, 1.15),
        RideTemplate("Axşam Restoran Gedişi", "Komfort+ cütlük", 4, 5.5, 1.22),
        RideTemplate("Hava Limanı Biznes Qarşılama", "Biznes qonaq", 5, 9.0, 1.48),
        RideTemplate("Korporativ Şirkət Sifarişi", "Menecer", 5, 8.5, 1.42),
        RideTemplate("Premium VIP Otel Transferi", "VIP Qonaq", 6, 14.0, 1.85)
    )

    val regionalTours: List<RegionalTourRoute> = listOf(
        RegionalTourRoute("Şamaxı Astro-Tur", 122, 165, 95L, 4, "Şamaxı VIP Tur Transferi"),
        RegionalTourRoute("Quba & Şahdağ", 168, 195, 135L, 5, "Quba Dağ İstirahət Transferi"),
        RegionalTourRoute("Qəbələ Kurort", 215, 225, 175L, 5, "Qəbələ VIP Ailəvi Transfer"),
        RegionalTourRoute("Şuşa Otel & Zəfər Yolu", 340, 270, 265L, 6, "Şuşa Xüsusi VIP Səfər")
    )

    val driverPool: List<DriverCandidate> = listOf(
        DriverCandidate("drv_risk_1", "Rauf Qasımov", 2, 49, DriverTier.RISKY, 26L, 180L, "Zəif təcrübə — avtobus zolağı cəriməsi riski yüksəkdir"),
        DriverCandidate("drv_risk_2", "Emin Tahirov", 2, 56, DriverTier.RISKY, 28L, 210L, "Sürətli sürür, maşını və təkərləri tez aşındırır"),
        DriverCandidate("drv_std_1", "Vüsal Rəhimov", 3, 73, DriverTier.STANDARD, 38L, 420L, "Sabit şəhər sürüşü, orta cərimə riski"),
        DriverCandidate("drv_std_2", "Fərid Məmmədli", 3, 77, DriverTier.STANDARD, 40L, 480L, "Gecə növbəsi sürücüsü, sakit sürüş"),
        DriverCandidate("drv_std_3", "Kamran Həsənov", 4, 83, DriverTier.STANDARD, 48L, 680L, "Mərkəz küçələrini və kameraları yaxşı bilir"),
        DriverCandidate("drv_pro_1", "Nurlan Babayev", 4, 90, DriverTier.PRO, 55L, 920L, "Hibrid qənaətçi, qaydalara tam əməl edir"),
        DriverCandidate("drv_pro_2", "Tural Quliyev", 5, 94, DriverTier.PRO, 65L, 1_250L, "VIP və Qəbələ/Quba eksperti, yüksək ustalıq"),
        DriverCandidate("drv_pro_3", "Orxan İsmayılov", 5, 98, DriverTier.PRO, 72L, 1_450L, "5★ Sıfır gecikmə, qüsursuz peşəkar sürüş")
    )

    val breakdownReasons: List<String> = listOf(
        "Mühərrik qızdı və soyutma borusu deşildi",
        "Ön asqı şarovoyu qırıldı, hərəkət mümkün deyil",
        "Termostat və su pompası sıradan çıxdı",
        "Sürət qutusu nasazlığı — təcili servis lazımdır",
        "Təkər partladı və disk əyildi"
    )

    val usedCarDefectNotes: List<String> = listOf(
        "Motor yağı dəyişilməli, yürüş yüksəkdir",
        "XARAB: Mühərrik qızır, ehtiyat hissə tələb edir",
        "XARAB: Ön asqı və təkərlər sıradan çıxıb",
        "Hibrid batareyası zəifdir, bərpa lazımdır",
        "Kuzovda cızıqlar, əyləc bəndi dəyişilməlidir"
    )

    val weatherSurges: List<WeatherSurgeState> = listOf(
        WeatherSurgeState("normal", "Normal Bakı Trafiki", "Standart tariflər aktivdir", 1.00, 1.00),
        WeatherSurgeState("morning_rush", "Səhər Pik Saatı", "Qiymətlər +25% artıb", 1.25, 0.88),
        WeatherSurgeState("rain", "Yağışlı Hava", "Yüksək tələbat (+35% tarif)", 1.35, 0.85),
        WeatherSurgeState("airport_wave", "Hava Limanı Dalğası", "Transfer qiymətləri +40%", 1.40, 1.00),
        WeatherSurgeState("evening_rush", "Axşam Pik Saatı", "Sıx tıxac, +28% əlavə tarif", 1.28, 0.82),
        WeatherSurgeState("night_calm", "Gecə Tarifi", "Sürətli yollar (+20% tarif)", 1.20, 1.15)
    )

    val roadDilemmas: List<RoadDilemmaEvent> = listOf(
        RoadDilemmaEvent(
            id = "hurry",
            title = "Müştəri Tələsir!",
            description = "Sərnişin iclasa gecikdiyini deyir və ara küçələrlə daha sürətli getməyi xahiş edir.",
            optionATitle = "Qısa yolla sür",
            optionASubtitle = "+₼ 8 bəxşiş, maşın vəziyyəti -5%",
            optionADeltaAzn = 8L,
            optionADeltaCondition = -5,
            optionADeltaReputation = 1,
            optionBTitle = "Təhlükəsiz sür",
            optionBSubtitle = "+1 Etibar, əlavə aşınma yoxdur",
            optionBDeltaAzn = 0L,
            optionBDeltaCondition = 0,
            optionBDeltaReputation = 1
        ),
        RoadDilemmaEvent(
            id = "lost_phone",
            title = "Unudulmuş Telefon",
            description = "Müştəri düşəndən 2 dəqiqə sonra sürücü arxa oturacaqda smartfon tapdı.",
            optionATitle = "Geri dönüb təhvil ver",
            optionASubtitle = "+₼ 15 təşəkkür bəxşişi və +3 Etibar",
            optionADeltaAzn = 15L,
            optionADeltaCondition = -1,
            optionADeltaReputation = 3,
            optionBTitle = "Ofisə saxla",
            optionBSubtitle = "Müştəri ofisdən götürəcək (+1 Etibar)",
            optionBDeltaAzn = 0L,
            optionBDeltaCondition = 0,
            optionBDeltaReputation = 1
        ),
        RoadDilemmaEvent(
            id = "bus_lane_choice",
            title = "Qarşıda Sıx Tıxac!",
            description = "Heydər Əliyev prospektində tıxac var. Sürücü avtobus zolağına keçməyi soruşur.",
            optionATitle = "Avtobus zolağına keçmə",
            optionASubtitle = "Qayda pozulmur (+1 Etibar)",
            optionADeltaAzn = 0L,
            optionADeltaCondition = 0,
            optionADeltaReputation = 1,
            optionBTitle = "Risk et, sürətli get",
            optionBSubtitle = "+₼ 6 bonus, amma ₼ 40 DYP cəriməsi riski!",
            optionBDeltaAzn = -34L,
            optionBDeltaCondition = -2,
            optionBDeltaReputation = -1
        ),
        RoadDilemmaEvent(
            id = "tourist_guide",
            title = "Xarici Turist Sərnişin",
            description = "Turist sərnişin Bulvarda 2 dəqiqə şəkil dayanacağı istəyir.",
            optionATitle = "Bulvarda dayan",
            optionASubtitle = "+₼ 12 bəxşiş və +2 Etibar",
            optionADeltaAzn = 12L,
            optionADeltaCondition = -1,
            optionADeltaReputation = 2,
            optionBTitle = "Birbaşa ünvana apar",
            optionBSubtitle = "Standart gediş (+1 Etibar)",
            optionBDeltaAzn = 2L,
            optionBDeltaCondition = 0,
            optionBDeltaReputation = 1
        )
    )

    val rivalCompanies: List<RivalTaxiCompany> = listOf(
        RivalTaxiCompany("Xəzər VIP Taksi", 420_000L, 11, 1_450),
        RivalTaxiCompany("Bakı Ekspress Park", 265_000L, 8, 920),
        RivalTaxiCompany("Abşeron Hibrid MMC", 155_000L, 6, 540),
        RivalTaxiCompany("Sahil Taksi Qrupu", 92_000L, 4, 310),
        RivalTaxiCompany("Nərimanov Karqo-Taksi", 48_000L, 2, 145),
        RivalTaxiCompany("Yeni Yol Taksi", 24_000L, 1, 52)
    )

    fun xpForNextLevel(level: Int): Int = 80 + (level - 1) * 65
}

private val azSymbols = DecimalFormatSymbols(Locale.US).apply {
    groupingSeparator = '.'
    decimalSeparator = ','
}
private val azIntFormat = DecimalFormat("#,##0", azSymbols)

fun formatAzn(amount: Long): String = "₼ ${azIntFormat.format(amount)}"
fun formatKm(km: Int): String = "${azIntFormat.format(km)} km"
