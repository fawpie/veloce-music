/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

package com.metrolist.desktop.veloce

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal data class WorldLandmass(
    val id: String,
    val nameEn: String,
    val nameTr: String,
    val color: Color,
    val centerLatDeg: Float,
    val centerLonDeg: Float,
    val galaxyLatDeg: Float,
    val galaxyLonDeg: Float,
    val popularityWeight: Float,
    val coastline: List<Pair<Float, Float>>, // (latDeg, lonDeg)
)

internal data class GenreNode(
    val id: String,
    val nameEn: String,
    val nameTr: String,
    val regionId: String,
    val parentId: String? = null,
    val relatedIds: List<String> = emptyList(),
    val latDeg: Float,
    val lonDeg: Float,
    val tier: Int, // 0 = Macro Landmass/Country, 1 = Major Subgenre, 2 = Micro/City/Scene
    val popularityWeight: Float,
    val descEn: String,
    val descTr: String,
    val playlistQuery: String,
    val iconicArtists: List<String> = emptyList(),
)

internal fun pointInPolygon(
    pt: Offset,
    poly: List<Offset>,
): Boolean {
    if (poly.size < 3) return false
    var inside = false
    var j = poly.lastIndex
    for (i in poly.indices) {
        val xi = poly[i].x
        val yi = poly[i].y
        val xj = poly[j].x
        val yj = poly[j].y
        val intersect = ((yi > pt.y) != (yj > pt.y)) && (pt.x < (xj - xi) * (pt.y - yi) / ((yj - yi).takeIf { abs(it) > 1e-6f } ?: 1e-6f) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

private fun pointInLatLonPoly(
    lat: Float,
    lon: Float,
    poly: List<Pair<Float, Float>>,
): Boolean = pointInPolygon(Offset(lon, lat), poly.map { Offset(it.second, it.first) })

internal val WorldLandmasses: List<WorldLandmass> =
    listOf(
        WorldLandmass(
            id = "na",
            nameEn = "North America",
            nameTr = "Kuzey Amerika",
            color = Color(0xFFF59E0B),
            centerLatDeg = 39f,
            centerLonDeg = -96f,
            galaxyLatDeg = 22f,
            galaxyLonDeg = -140f,
            popularityWeight = 1.48f,
            coastline =
                listOf(
                    68f to -164f, 70f to -135f, 65f to -95f, 58f to -64f, 46f to -60f,
                    41f to -70f, 35f to -76f, 25f to -80f, 29f to -90f, 21f to -97f,
                    15f to -88f, 10f to -84f, 16f to -98f, 24f to -109f, 32f to -117f,
                    41f to -124f, 49f to -126f, 59f to -140f, 61f to -162f,
                ),
        ),
        WorldLandmass(
            id = "greenland",
            nameEn = "Greenland & Arctic",
            nameTr = "Grönland & Arktik",
            color = Color(0xFF93C5FD),
            centerLatDeg = 72f,
            centerLonDeg = -42f,
            galaxyLatDeg = 58f,
            galaxyLonDeg = -100f,
            popularityWeight = 0.72f,
            coastline =
                listOf(
                    82f to -34f, 78f to -20f, 70f to -22f, 61f to -44f, 66f to -54f, 76f to -66f, 82f to -50f,
                ),
        ),
        WorldLandmass(
            id = "caribbean",
            nameEn = "Caribbean",
            nameTr = "Karayipler",
            color = Color(0xFF10B981),
            centerLatDeg = 19f,
            centerLonDeg = -74f,
            galaxyLatDeg = -10f,
            galaxyLonDeg = -110f,
            popularityWeight = 1.04f,
            coastline =
                listOf(
                    23f to -84f, 23f to -74f, 20f to -65f, 16f to -61f, 13f to -61f, 17f to -77f, 20f to -82f,
                ),
        ),
        WorldLandmass(
            id = "sa",
            nameEn = "South America",
            nameTr = "Güney Amerika",
            color = Color(0xFF22C55E),
            centerLatDeg = -14f,
            centerLonDeg = -58f,
            galaxyLatDeg = -34f,
            galaxyLonDeg = -72f,
            popularityWeight = 1.24f,
            coastline =
                listOf(
                    11f to -75f, 11f to -62f, 5f to -52f, -1f to -48f, -6f to -35f,
                    -15f to -39f, -23f to -43f, -34f to -53f, -42f to -64f, -54f to -68f,
                    -52f to -75f, -38f to -74f, -22f to -70f, -12f to -77f, -2f to -80f,
                ),
        ),
        WorldLandmass(
            id = "uk",
            nameEn = "UK & Ireland",
            nameTr = "Birleşik Krallık & İrlanda",
            color = Color(0xFFEF4444),
            centerLatDeg = 54f,
            centerLonDeg = -2.5f,
            galaxyLatDeg = 38f,
            galaxyLonDeg = -38f,
            popularityWeight = 1.38f,
            coastline =
                listOf(
                    58.6f to -5.5f, 58.5f to -2.5f, 55.8f to -1.8f, 52.8f to 1.6f,
                    50.9f to 1.2f, 50.1f to -5.5f, 52.3f to -4.8f, 54.4f to -3.6f,
                    55.2f to -6.5f, 53.3f to -9.5f, 51.6f to -9.8f, 54.2f to -7.8f,
                ),
        ),
        WorldLandmass(
            id = "iceland",
            nameEn = "Iceland",
            nameTr = "İzlanda",
            color = Color(0xFF60A5FA),
            centerLatDeg = 65f,
            centerLonDeg = -18f,
            galaxyLatDeg = 54f,
            galaxyLonDeg = -64f,
            popularityWeight = 0.85f,
            coastline =
                listOf(
                    66.5f to -23.5f, 66.4f to -14.5f, 64.0f to -14.0f, 63.6f to -21.5f, 65.0f to -24.0f,
                ),
        ),
        WorldLandmass(
            id = "eu",
            nameEn = "Mainland Europe",
            nameTr = "Kıta Avrupası",
            color = Color(0xFF6366F1),
            centerLatDeg = 47.5f,
            centerLonDeg = 10f,
            galaxyLatDeg = 28f,
            galaxyLonDeg = 0f,
            popularityWeight = 1.35f,
            coastline =
                listOf(
                    43f to -9f, 48f to -4f, 51f to 2f, 54.5f to 8.5f, 54f to 19f,
                    51f to 23f, 47f to 25f, 43f to 28f, 38f to 23f, 40f to 18f,
                    38f to 15f, 43f to 10f, 41f to 2f, 36f to -5f,
                ),
        ),
        WorldLandmass(
            id = "scand",
            nameEn = "Scandinavia",
            nameTr = "İskandinavya",
            color = Color(0xFF818CF8),
            centerLatDeg = 63f,
            centerLonDeg = 16f,
            galaxyLatDeg = 52f,
            galaxyLonDeg = 32f,
            popularityWeight = 1.15f,
            coastline =
                listOf(
                    58f to 5f, 64f to 10f, 70.5f to 20f, 70.5f to 29f, 65f to 29f,
                    60f to 28f, 60f to 21f, 56f to 14f, 58f to 11f,
                ),
        ),
        WorldLandmass(
            id = "tr",
            nameEn = "Anatolia & Turkey",
            nameTr = "Anadolu & Türkiye",
            color = Color(0xFF14B8A6),
            centerLatDeg = 39.2f,
            centerLonDeg = 34.5f,
            galaxyLatDeg = 8f,
            galaxyLonDeg = 38f,
            popularityWeight = 1.24f,
            coastline =
                listOf(
                    41.8f to 26.2f, 42.1f to 35.0f, 41.5f to 41.6f, 39.5f to 44.5f,
                    36.8f to 41.8f, 36.1f to 36.0f, 36.4f to 30.2f, 37.8f to 26.8f,
                ),
        ),
        WorldLandmass(
            id = "africa",
            nameEn = "Africa",
            nameTr = "Afrika",
            color = Color(0xFF84CC16),
            centerLatDeg = 4f,
            centerLonDeg = 20f,
            galaxyLatDeg = -28f,
            galaxyLonDeg = 22f,
            popularityWeight = 1.26f,
            coastline =
                listOf(
                    35f to -6f, 37f to 10f, 31f to 32f, 12f to 44f, 10f to 51f,
                    -2f to 41f, -15f to 40f, -26f to 33f, -34f to 20f, -22f to 14f,
                    -5f to 12f, 4f to 9f, 5f to -4f, 14f to -17f, 28f to -13f,
                ),
        ),
        WorldLandmass(
            id = "madagascar",
            nameEn = "Madagascar",
            nameTr = "Madagaskar",
            color = Color(0xFFA3E635),
            centerLatDeg = -19f,
            centerLonDeg = 46.5f,
            galaxyLatDeg = -46f,
            galaxyLonDeg = 52f,
            popularityWeight = 0.78f,
            coastline =
                listOf(
                    -12f to 49f, -16f to 50f, -25f to 47f, -25f to 44f, -16f to 45f,
                ),
        ),
        WorldLandmass(
            id = "me",
            nameEn = "Middle East",
            nameTr = "Orta Doğu",
            color = Color(0xFFF97316),
            centerLatDeg = 26f,
            centerLonDeg = 46f,
            galaxyLatDeg = -8f,
            galaxyLonDeg = 68f,
            popularityWeight = 1.08f,
            coastline =
                listOf(
                    35.5f to 36f, 35.5f to 48f, 33f to 58f, 25f to 60f, 13f to 45f,
                    18f to 40f, 29f to 35f,
                ),
        ),
        WorldLandmass(
            id = "russia",
            nameEn = "Russia & Eurasia",
            nameTr = "Rusya & Avrasya",
            color = Color(0xFFA855F7),
            centerLatDeg = 60f,
            centerLonDeg = 75f,
            galaxyLatDeg = 46f,
            galaxyLonDeg = 84f,
            popularityWeight = 1.18f,
            coastline =
                listOf(
                    60f to 29f, 69f to 33f, 73f to 75f, 71f to 130f, 66f to 168f,
                    55f to 160f, 48f to 135f, 50f to 90f, 47f to 52f, 45f to 38f, 52f to 30f,
                ),
        ),
        WorldLandmass(
            id = "india",
            nameEn = "India & South Asia",
            nameTr = "Hindistan & Güney Asya",
            color = Color(0xFFFB923C),
            centerLatDeg = 21f,
            centerLonDeg = 78f,
            galaxyLatDeg = -18f,
            galaxyLonDeg = 104f,
            popularityWeight = 1.18f,
            coastline =
                listOf(
                    33f to 70f, 31f to 79f, 27f to 89f, 22f to 91f, 16f to 82f,
                    7f to 78f, 12f to 74f, 23f to 68f,
                ),
        ),
        WorldLandmass(
            id = "east_asia",
            nameEn = "China & East Asia",
            nameTr = "Çin & Doğu Asya",
            color = Color(0xFFF43F5E),
            centerLatDeg = 34f,
            centerLonDeg = 108f,
            galaxyLatDeg = 16f,
            galaxyLonDeg = 122f,
            popularityWeight = 1.16f,
            coastline =
                listOf(
                    45f to 88f, 48f to 120f, 42f to 124f, 35f to 120f, 23f to 118f,
                    22f to 106f, 26f to 98f, 34f to 86f,
                ),
        ),
        WorldLandmass(
            id = "korea",
            nameEn = "Korean Peninsula",
            nameTr = "Kore Yarımadası",
            color = Color(0xFFEC4899),
            centerLatDeg = 37f,
            centerLonDeg = 127.5f,
            galaxyLatDeg = 24f,
            galaxyLonDeg = 152f,
            popularityWeight = 1.18f,
            coastline =
                listOf(
                    40.5f to 124.5f, 40.5f to 129.2f, 35.0f to 129.3f, 34.5f to 126.2f, 38.0f to 125.5f,
                ),
        ),
        WorldLandmass(
            id = "japan",
            nameEn = "Japan",
            nameTr = "Japonya",
            color = Color(0xFFFB7185),
            centerLatDeg = 36.5f,
            centerLonDeg = 138.5f,
            galaxyLatDeg = 4f,
            galaxyLonDeg = 166f,
            popularityWeight = 1.25f,
            coastline =
                listOf(
                    45f to 141f, 43f to 145f, 38f to 141f, 34.5f to 139f, 31.5f to 131f,
                    34f to 130f, 37f to 136f, 41f to 140f,
                ),
        ),
        WorldLandmass(
            id = "se_asia",
            nameEn = "Southeast Asia",
            nameTr = "Güneydoğu Asya",
            color = Color(0xFF2DD4BF),
            centerLatDeg = 8f,
            centerLonDeg = 108f,
            galaxyLatDeg = -22f,
            galaxyLonDeg = 142f,
            popularityWeight = 1.06f,
            coastline =
                listOf(
                    21f to 97f, 20f to 108f, 15f to 122f, 2f to 126f, -8f to 118f,
                    -7f to 105f, 3f to 98f, 14f to 98f,
                ),
        ),
        WorldLandmass(
            id = "oceania",
            nameEn = "Australia",
            nameTr = "Avustralya",
            color = Color(0xFF34D399),
            centerLatDeg = -25f,
            centerLonDeg = 134f,
            galaxyLatDeg = -46f,
            galaxyLonDeg = 168f,
            popularityWeight = 1.05f,
            coastline =
                listOf(
                    -12f to 131f, -12f to 142f, -24f to 153f, -37f to 150f,
                    -38f to 139f, -32f to 127f, -34f to 115f, -21f to 114f,
                ),
        ),
        WorldLandmass(
            id = "nz",
            nameEn = "New Zealand",
            nameTr = "Yeni Zelanda",
            color = Color(0xFF6EE7B7),
            centerLatDeg = -42f,
            centerLonDeg = 172f,
            galaxyLatDeg = -54f,
            galaxyLonDeg = -148f,
            popularityWeight = 0.85f,
            coastline =
                listOf(
                    -35f to 173f, -38f to 178f, -46f to 168f, -45f to 166f, -39f to 174f,
                ),
        ),
        WorldLandmass(
            id = "atlantis",
            nameEn = "Atlantis (Digital & Borderless)",
            nameTr = "Atlantis (Dijital & Sınırsız)",
            color = Color(0xFF38BDF8),
            centerLatDeg = 25f,
            centerLonDeg = -40f,
            galaxyLatDeg = -4f,
            galaxyLonDeg = -78f,
            popularityWeight = 1.28f,
            coastline =
                listOf(
                    33f to -45f, 33f to -35f, 25f to -30f, 17f to -35f, 17f to -45f, 25f to -50f,
                ),
        ),
    )

private val LandmassById: Map<String, WorldLandmass> = WorldLandmasses.associateBy { it.id }

internal fun galaxyCoordsForNode(node: GenreNode): Pair<Float, Float> {
    val land = LandmassById[node.regionId] ?: return node.latDeg to node.lonDeg
    val dLat = (node.latDeg - land.centerLatDeg) * 0.72f
    val dLon = (node.lonDeg - land.centerLonDeg) * 0.72f
    return (land.galaxyLatDeg + dLat).coerceIn(-78f, 78f) to (land.galaxyLonDeg + dLon)
}

private fun clampInsideLandmass(node: GenreNode): GenreNode {
    val land = LandmassById[node.regionId] ?: return node
    if (pointInLatLonPoly(node.latDeg, node.lonDeg, land.coastline)) return node
    var lat = node.latDeg
    var lon = node.lonDeg
    for (step in 1..12) {
        val t = step / 12f
        val tryLat = lat + (land.centerLatDeg - lat) * t
        val tryLon = lon + (land.centerLonDeg - lon) * t
        if (pointInLatLonPoly(tryLat, tryLon, land.coastline)) {
            return node.copy(latDeg = tryLat, lonDeg = tryLon)
        }
    }
    return node.copy(latDeg = land.centerLatDeg, lonDeg = land.centerLonDeg)
}

private fun g(
    id: String,
    en: String,
    tr: String,
    region: String,
    lat: Float,
    lon: Float,
    tier: Int,
    pop: Float,
    parent: String? = null,
    rel: List<String> = emptyList(),
    descEn: String,
    descTr: String,
    query: String,
    artists: List<String> = emptyList(),
): GenreNode =
    GenreNode(
        id = id,
        nameEn = en,
        nameTr = tr,
        regionId = region,
        parentId = parent,
        relatedIds = rel,
        latDeg = lat,
        lonDeg = lon,
        tier = tier,
        popularityWeight = pop,
        descEn = descEn,
        descTr = descTr,
        playlistQuery = query,
        iconicArtists = artists,
    )

internal val CoreGenres: List<GenreNode> =
    listOf(
        // --- ANATOLIA & TURKEY (10) ---
        g("anadolu_rock", "Anadolu Rock", "Anadolu Rock", "tr", 39.8f, 33.2f, 0, 1.55f, null, listOf("turkish_psych", "turkish_folk"), "Fusing Turkish folk melodies with fuzzy psychedelic guitars.", "Türk halk ezgilerini saykodelik gitarlarla buluşturan efsane akım.", "Anadolu Rock Classics", listOf("Barış Manço", "Cem Karaca", "Erkin Koray")),
        g("turkish_pop", "Turkish Pop", "Türkçe Pop", "tr", 40.9f, 29.2f, 1, 1.48f, "anadolu_rock", listOf("turkish_rap"), "Iconic Anatolian pop hooks spanning 90s nostalgia to modern hits.", "90'lardan günümüze uzanan Türkçe pop klasikleri ve modern hitler.", "Türkçe Pop Hits", listOf("Tarkan", "Sezen Aksu", "Mabel Matiz")),
        g("turkish_rap", "Türkçe Rap", "Türkçe Rap", "tr", 40.6f, 30.8f, 1, 1.42f, "anadolu_rock", listOf("trap", "boombap"), "Boom-bap lyricism and modern trap from Istanbul and Ankara streets.", "İstanbul ve Ankara sokaklarından boom-bap ve modern trap.", "Türkçe Rap Hits", listOf("Ceza", "Sagopa Kajmer", "Ezhel")),
        g("arabesk", "Arabesk", "Arabesk", "tr", 37.3f, 36.2f, 1, 1.25f, "anadolu_rock", listOf("turkish_folk"), "Deeply emotional string arrangements and yearning Anatolian vocals.", "Derin yaylı düzenlemeleri ve içli Anadolu vokalleri.", "Arabesk Klasikleri", listOf("Müslüm Gürses", "Orhan Gencebay", "Ferdi Tayfur")),
        g("turkish_folk", "Turkish Folk (Türkü)", "Türk Halk Müziği", "tr", 38.8f, 37.6f, 2, 1.15f, "anadolu_rock", listOf("anadolu_rock"), "Bağlama-driven timeless Anatolian folk ballads.", "Bağlama eşliğinde köklü Anadolu türküleri.", "Türk Halk Müziği", listOf("Neşet Ertaş", "Aşık Veysel", "Musa Eroğlu")),
        g("turkish_psych", "Turkish Psychedelic", "Türk Saykodelik", "tr", 38.5f, 27.6f, 2, 1.12f, "anadolu_rock", listOf("psych_rock"), "Hypnotic saz riffs, analog synths and vintage Anatolian funk.", "Hipnotik saz riffleri, analog synth ve vintage Anadolu funk.", "Turkish Psychedelic Rock", listOf("Altın Gün", "Gaye Su Akyol", "Selda Bağcan")),
        g("turkish_indie", "Turkish Indie & Alt", "Türkçe Alternatif", "tr", 39.9f, 32.6f, 2, 1.18f, "turkish_pop", listOf("indie_rock"), "Dreamy guitars and poetic modern Istanbul indie.", "Düşsel gitarlar ve modern İstanbul alternatif sahnesi.", "Türkçe Alternatif", listOf("Duman", "Mor ve Ötesi", "Büyük Ev Ablukada")),
        g("turkish_fasil", "Turkish Classical & Fasıl", "Türk Sanat Müziği", "tr", 40.3f, 28.4f, 2, 0.92f, "anadolu_rock", emptyList(), "Ottoman makam traditions with kanun, oud and ney.", "Kanun, ud ve ney eşliğinde klasik Türk makam müziği.", "Türk Sanat Müziği", listOf("Zeki Müren", "Müzeyyen Senar")),
        g("turkish_darkwave", "Turkish Synth & Darkwave", "Türkçe Darkwave", "tr", 39.2f, 31.0f, 2, 0.95f, "turkish_indie", listOf("darkwave"), "Cold analog synths and moody Turkish underground vocals.", "Soğuk analog synth'ler ve karanlık yeraltı Türkçe vokaller.", "Turkish Darkwave Synth", listOf("Jakuzi", "She Past Away")),
        g("karadeniz_folk", "Karadeniz Folk", "Karadeniz Müziği", "tr", 41.0f, 39.7f, 2, 0.92f, "turkish_folk", emptyList(), "Energetic kemençe rhythms and Black Sea highlands.", "Kemençe ve tulum eşliğinde Karadeniz ezgileri.", "Karadeniz Müzikleri", listOf("Kazım Koyuncu", "Volkan Konak")),

        // --- UK & IRELAND (14) ---
        g("uk_rock", "British Rock & Indie", "İngiliz Rock & Indie", "uk", 53.5f, -2.0f, 0, 1.50f, null, listOf("shoegaze", "post_punk"), "The historic heartland of British guitar bands.", "İngiliz gitar müziğinin tarihi kalbi.", "British Rock Classics", listOf("Arctic Monkeys", "Radiohead", "Oasis")),
        g("shoegaze", "Shoegaze", "Shoegaze", "uk", 51.8f, -1.4f, 1, 1.24f, "uk_rock", listOf("dream_pop", "post_punk"), "Walls of fuzz, dreamy delay pedals and ethereal vocals.", "Fuzz duvarları, yankılı pedallar ve rüya gibi vokaller.", "Shoegaze Classics", listOf("My Bloody Valentine", "Slowdive", "Lush")),
        g("post_punk", "Post-Punk", "Post-Punk", "uk", 53.6f, -2.3f, 1, 1.22f, "uk_rock", listOf("shoegaze", "gothic_rock"), "Angular basslines, stark drums and moody reverb.", "Keskin bas hatları ve karanlık atmosfer.", "Post-Punk Essentials", listOf("Joy Division", "The Cure", "Interpol")),
        g("britpop", "Britpop", "Britpop", "uk", 52.8f, -1.8f, 2, 1.15f, "uk_rock", listOf("indie_rock"), "Anthemic 90s British guitar pop.", "90'ların marş niteliğindeki İngiliz gitar popu.", "90s Britpop", listOf("Blur", "Pulp", "Oasis")),
        g("uk_drill", "UK Drill", "UK Drill", "uk", 51.4f, -0.2f, 1, 1.26f, "uk_rock", listOf("grime", "drill"), "Sliding 808s and icy London street flows.", "Kayan 808 basları ve Londra sokak rap'i.", "UK Drill Hits", listOf("Headie One", "Central Cee", "Digga D")),
        g("grime", "Grime", "Grime", "uk", 51.6f, -0.05f, 2, 1.04f, "uk_drill", listOf("uk_garage"), "140 BPM East London basslines and rapid-fire MCs.", "140 BPM Doğu Londra basları ve hızlı MC'ler.", "Grime Classics", listOf("Skepta", "Stormzy", "Wiley")),
        g("uk_garage", "UK Garage", "UK Garage", "uk", 51.2f, -0.6f, 2, 1.10f, "uk_drill", listOf("deep_house", "dubstep"), "Syncopated 2-step rhythms and soulful vocal chops.", "Senkoplu 2-step ritimler ve soul vokal kesimleri.", "UK Garage Classics", listOf("Craig David", "Disclosure", "MJ Cole")),
        g("dnb", "Drum & Bass", "Drum & Bass", "uk", 52.0f, -2.5f, 1, 1.24f, "uk_rock", listOf("jungle", "dubstep"), "High-speed breakbeats and heavy sub-bass.", "Yüksek tempolu breakbeat ve güçlü sub-bas.", "Drum and Bass Essentials", listOf("Pendulum", "Chase & Status", "Netsky")),
        g("jungle", "Jungle", "Jungle", "uk", 51.7f, -0.9f, 2, 0.96f, "dnb", listOf("dnb"), "Chopped Amen breaks and ragga bass pressure.", "Kesilmiş Amen break'leri ve ragga basları.", "Old School Jungle", listOf("Goldie", "LTJ Bukem", "Shy FX")),
        g("dubstep", "Dubstep", "Dubstep", "uk", 51.3f, -0.4f, 2, 1.12f, "dnb", listOf("uk_garage"), "Croydon-born 140 BPM wobble sub-bass.", "140 BPM derin bas ve dub yankıları.", "Classic Dubstep", listOf("Skream", "Benga", "Burial")),
        g("trip_hop", "Trip-Hop", "Trip-Hop", "uk", 51.45f, -2.6f, 2, 1.10f, "uk_rock", listOf("downtempo"), "Bristol downtempo beats, noir strings and smoke.", "Bristol çıkışlı karanlık downtempo ve sinematik hava.", "Bristol Trip-Hop", listOf("Massive Attack", "Portishead", "Tricky")),
        g("gothic_rock", "Gothic Rock", "Gotik Rock", "uk", 53.8f, -1.5f, 2, 1.00f, "post_punk", listOf("darkwave"), "Dramatic baritones, chorus guitars and nocturnal mood.", "Dramatik bariton vokaller ve gotik atmosfer.", "Gothic Rock Classics", listOf("Bauhaus", "Siouxsie and the Banshees", "The Sisters of Mercy")),
        g("british_metal", "British Heavy Metal", "İngiliz Heavy Metal", "uk", 52.5f, -1.9f, 2, 1.16f, "uk_rock", listOf("heavy_metal"), "Birmingham riffs that forged heavy metal.", "Heavy metali doğuran Birmingham riffleri.", "NWOBHM Classics", listOf("Black Sabbath", "Iron Maiden", "Judas Priest")),
        g("celtic_folk", "Irish & Celtic Folk", "Kelt & İrlanda Halk", "uk", 53.3f, -7.8f, 1, 1.04f, "uk_rock", emptyList(), "Fiddles, tin whistles and emerald storytelling.", "Kemanlar, flütler ve İrlanda halk ezgileri.", "Irish Celtic Folk", listOf("The Dubliners", "Clannad", "Lankum")),

        // --- NORTH AMERICA (26) ---
        g("hiphop", "Hip-Hop & Urban", "Hip-Hop & Rap", "na", 39.5f, -94.0f, 0, 1.65f, null, listOf("trap", "boombap"), "Global hip-hop powerhouse spanning Golden Era to modern icons.", "Altın çağdan günümüze küresel hip-hop merkezi.", "Hip-Hop Essentials", listOf("Kendrick Lamar", "Nas", "J. Cole")),
        g("trap", "Atlanta Trap", "Atlanta Trap", "na", 33.7f, -84.4f, 1, 1.48f, "hiphop", listOf("uk_drill", "phonk"), "Rolling hi-hats, booming 808s and Atlanta brass.", "Hızlı hi-hat'ler ve sert 808 basları.", "Atlanta Trap Essentials", listOf("Future", "Young Thug", "Travis Scott")),
        g("boombap", "NY Boom Bap", "NY Boom Bap", "na", 40.7f, -74.0f, 1, 1.24f, "hiphop", listOf("turkish_rap"), "Dusty jazz samples and crisp 90s New York drums.", "Caz sample'ları ve sert 90'lar New York davulları.", "90s Boom Bap Classics", listOf("Wu-Tang Clan", "Mobb Deep", "Gang Starr")),
        g("gfunk", "West Coast G-Funk", "Batı Yakası G-Funk", "na", 34.0f, -118.2f, 2, 1.18f, "hiphop", listOf("funk"), "Sun-soaked California synths and laid-back basslines.", "Kaliforniya güneşinde analog synth ve bas yürüyüşleri.", "West Coast G-Funk", listOf("Dr. Dre", "Snoop Dogg", "Warren G")),
        g("phonk", "Memphis Phonk", "Memphis Phonk", "na", 35.1f, -90.0f, 2, 1.20f, "trap", listOf("drift_phonk"), "Lo-fi Memphis vocal chops and dark cowbells.", "Lo-fi Memphis vokalleri ve karanlık cowbell ritimleri.", "Memphis Phonk", listOf("Tommy Wright III", "DJ Smokey", "Pharmacist")),
        g("cloud_rap", "Cloud Rap", "Cloud Rap", "na", 37.8f, -122.4f, 2, 1.06f, "hiphop", listOf("dream_pop"), "Hazy reverb pads and weightless atmospheric flows.", "Rüyamsı yankılı synth'ler ve puslu vokal atmosferi.", "Cloud Rap Essentials", listOf("A\$AP Rocky", "Yung Lean", "Clams Casino")),
        g("pop_rnb", "Pop & Contemporary R&B", "Pop & Modern R&B", "na", 38.0f, -80.0f, 0, 1.56f, null, listOf("neo_soul", "synth_pop"), "Chart-topping North American pop and silky R&B.", "Zirveye oynayan pop ve ipeksi R&B.", "Top Pop & R&B", listOf("The Weeknd", "SZA", "Frank Ocean")),
        g("neo_soul", "Neo-Soul", "Neo-Soul", "na", 39.9f, -75.2f, 1, 1.16f, "pop_rnb", listOf("soul_motown", "jazz"), "Warm Rhodes chords and organic groove.", "Sıcak Rhodes akorları ve organik groove.", "Neo-Soul Classics", listOf("Erykah Badu", "D'Angelo", "Anderson .Paak")),
        g("soul_motown", "Soul & Motown", "Soul & Motown", "na", 42.3f, -83.1f, 2, 1.22f, "pop_rnb", listOf("funk"), "Timeless Detroit horns and heartfelt soul vocals.", "Detroit çıkışlı zamansız soul klasikleri.", "Motown Soul Classics", listOf("Marvin Gaye", "Stevie Wonder", "Aretha Franklin")),
        g("funk", "Funk & Groove", "Funk & Groove", "na", 39.1f, -84.5f, 2, 1.18f, "soul_motown", listOf("disco"), "Slap basslines, horn stabs and pure rhythm.", "Slap baslar, nefesliler ve saf ritim.", "70s Funk Classics", listOf("Parliament", "Earth, Wind & Fire", "James Brown")),
        g("jazz", "New Orleans Jazz", "New Orleans Caz", "na", 29.9f, -90.1f, 1, 1.26f, "pop_rnb", listOf("blues", "bossa_nova"), "Brass improvisation, swing and warm horns.", "Doğaçlama nefesliler ve swing ruhu.", "Classic Jazz Essentials", listOf("Miles Davis", "John Coltrane", "Chet Baker")),
        g("blues", "Delta & Chicago Blues", "Blues", "na", 33.5f, -90.8f, 1, 1.18f, "jazz", listOf("country"), "Soulful bends, 12-bar progressions and raw grit.", "Duygulu gitar bend'leri ve klasik blues.", "Blues Legends", listOf("B.B. King", "Muddy Waters", "Stevie Ray Vaughan")),
        g("country", "Country", "Country", "na", 36.1f, -86.7f, 1, 1.32f, "blues", listOf("bluegrass"), "Acoustic storytelling from Nashville.", "Nashville'den akustik hikaye anlatıcılığı.", "Country Classics", listOf("Johnny Cash", "Chris Stapleton", "Dolly Parton")),
        g("bluegrass", "Bluegrass", "Bluegrass", "na", 37.8f, -84.8f, 2, 0.94f, "country", listOf("country"), "Virtuosic banjo, mandolin and Appalachian harmonies.", "Hızlı banjo, mandolin ve dağ ezgileri.", "Bluegrass Essentials", listOf("Billy Strings", "Alison Krauss")),
        g("detroit_techno", "Detroit Techno", "Detroit Tekno", "na", 42.5f, -83.6f, 2, 1.12f, "hiphop", listOf("berlin_techno", "chicago_house"), "Futuristic analog machines born in Detroit.", "Detroit'te doğan fütüristik analog tekno.", "Detroit Techno Classics", listOf("Jeff Mills", "Derrick May", "Carl Craig")),
        g("chicago_house", "Chicago House", "Chicago House", "na", 41.8f, -87.6f, 1, 1.24f, "soul_motown", listOf("deep_house", "french_house"), "The original four-on-the-floor warehouse groove.", "Four-on-the-floor kulüp ritminin doğuşu.", "Chicago House Classics", listOf("Frankie Knuckles", "Larry Heard", "Kerri Chandler")),
        g("deep_house", "Deep House", "Deep House", "na", 43.2f, -89.0f, 2, 1.20f, "chicago_house", listOf("uk_garage"), "Lush chords, warm sub-bass and hypnotic flow.", "Derin akorlar ve hipnotik kulüp akışı.", "Deep House Essentials", listOf("Disclosure", "Black Coffee", "Lane 8")),
        g("grunge", "Seattle Grunge", "Seattle Grunge", "na", 47.6f, -122.3f, 1, 1.25f, "indie_rock", listOf("alt_rock"), "Raw 90s Pacific Northwest distortion.", "90'lar Seattle çıkışlı ham gitar müziği.", "90s Grunge Essentials", listOf("Nirvana", "Soundgarden", "Pearl Jam")),
        g("midwest_emo", "Midwest Emo & Math", "Midwest Emo", "na", 40.1f, -88.2f, 2, 1.02f, "indie_rock", listOf("math_rock_jp"), "Twinkly open-tuned guitars and heartfelt confessions.", "Akortlu tınlayan gitarlar ve içten vokaller.", "Midwest Emo Essentials", listOf("American Football", "Modern Baseball", "Tiny Moving Parts")),
        g("indie_rock", "US Indie Rock", "Amerikan Indie Rock", "na", 45.5f, -122.6f, 1, 1.32f, "hiphop", listOf("uk_rock", "shoegaze"), "College radio favorites and fuzz-pop.", "Kolej radyosu klasikleri ve modern indie.", "Indie Rock Essentials", listOf("The Strokes", "Vampire Weekend", "Arcade Fire")),
        g("pop_punk", "Pop-Punk", "Pop-Punk", "na", 33.1f, -117.2f, 2, 1.15f, "indie_rock", listOf("grunge"), "Fast power chords and teenage anthems.", "Hızlı power akorlar ve enerjik nakaratlar.", "Pop-Punk Classics", listOf("Blink-182", "Green Day", "Paramore")),
        g("nu_metal", "Nu-Metal", "Nu-Metal", "na", 35.3f, -119.0f, 2, 1.18f, "grunge", listOf("heavy_metal"), "Drop-tuned riffs, turntables and angst.", "Ağır riffler, scratch'ler ve yüksek enerji.", "Nu-Metal Essentials", listOf("Linkin Park", "Deftones", "System Of A Down")),
        g("surf_rock", "Surf Rock", "Surf Rock", "na", 33.8f, -118.4f, 2, 0.92f, "indie_rock", emptyList(), "Spring-reverb twang and California waves.", "Yaylı reverb gitarlar ve Kaliforniya dalgaları.", "Surf Rock Classics", listOf("Dick Dale", "The Ventures")),
        g("canadian_indie", "Canadian Indie & Synth", "Kanada Indie & Synth", "na", 45.5f, -73.6f, 1, 1.10f, "indie_rock", listOf("synth_pop"), "Montreal & Toronto lush orchestral indie and electronic.", "Montreal ve Toronto'dan orkestral indie ve elektronik.", "Canadian Indie Essentials", listOf("Metric", "Kaytranada", "Grimes")),
        g("mexican_corridos", "Regional Mexican & Corridos", "Meksika & Corridos", "na", 22.0f, -101.0f, 1, 1.24f, "hiphop", listOf("latin_pop"), "Brass bands, twelve-string requinto and modern corridos.", "Bakır nefesliler ve modern corridos tumbados.", "Corridos Tumbados Hits", listOf("Peso Pluma", "Natanael Cano", "Fuerza Regida")),
        g("native_arctic", "Arctic & Inuit Throat", "Arktik & Inuit Müziği", "greenland", 71.0f, -42.0f, 0, 0.85f, null, emptyList(), "Ethereal Greenlandic folk, throat singing and glacial indie.", "Grönland halk ezgileri ve buzul indie atmosferi.", "Arctic Indie Folk", listOf("Nanook", "Tanya Tagaq")),

        // --- CARIBBEAN (6) ---
        g("reggae", "Reggae", "Reggae", "caribbean", 18.1f, -77.3f, 0, 1.32f, null, listOf("dub", "dancehall"), "Kingston offbeat skank and warm sunshine bass.", "Kingston çıkışlı offbeat ritimler ve sıcak baslar.", "Reggae Classics", listOf("Bob Marley", "Peter Tosh", "Burning Spear")),
        g("dub", "Dub", "Dub", "caribbean", 17.9f, -76.8f, 1, 1.05f, "reggae", listOf("trip_hop", "ambient"), "Tape delays, spring reverb and stripped-back bass.", "Bant eko, reverb ve derin bas deneyleri.", "Classic Dub Reggae", listOf("King Tubby", "Lee Scratch Perry", "Scientist")),
        g("dancehall", "Dancehall", "Dancehall", "caribbean", 18.4f, -77.0f, 1, 1.18f, "reggae", listOf("reggaeton", "afrobeats"), "Heavy digital riddims and high-energy Jamaican flows.", "Dijital riddim'ler ve yüksek enerjili Jamaika akışı.", "Dancehall Hits", listOf("Sean Paul", "Vybz Kartel", "Popcaan")),
        g("ska", "Ska & Rocksteady", "Ska & Rocksteady", "caribbean", 18.2f, -77.8f, 2, 0.96f, "reggae", listOf("reggae"), "Upbeat brass horns and 60s Kingston dancefloor.", "Hareketli nefesliler ve 60'lar Jamaika dans ritmi.", "Jamaican Ska Classics", listOf("The Skatalites", "Toots and the Maytals")),
        g("salsa_cuban", "Son Cubano & Salsa", "Son Cubano & Salsa", "caribbean", 21.5f, -78.5f, 1, 1.16f, "reggae", listOf("salsa"), "Clave percussion, tres guitar and Havana brass.", "Clave perküsyonu ve Havana nefeslileri.", "Buena Vista Salsa", listOf("Buena Vista Social Club", "Celia Cruz")),
        g("calypso_soca", "Soca & Calypso", "Soca & Calypso", "caribbean", 14.5f, -61.5f, 2, 0.90f, "dancehall", emptyList(), "Trinidad carnival steelpans and infectious tempo.", "Karnaval steelpan davulları ve coşkulu ritim.", "Soca Carnival Hits", listOf("Machel Montano", "Kes")),

        // --- SOUTH AMERICA (11) ---
        g("latin_pop", "Latin Pop & Reggaeton", "Latin Pop & Reggaeton", "sa", -12.0f, -60.0f, 0, 1.54f, null, listOf("salsa", "baile_funk"), "Contagious dembow rhythms and vibrant Latin melodies.", "Dembow ritimleri ve canlı Latin melodileri.", "Latin Hits", listOf("Bad Bunny", "J Balvin", "Shakira")),
        g("reggaeton", "Reggaeton", "Reggaeton", "sa", 6.2f, -75.5f, 1, 1.40f, "latin_pop", listOf("dancehall", "latin_trap"), "Medellín and Caribbean-inspired dembow anthems.", "Dembow ritimli küresel Latin dans parçaları.", "Reggaeton Classics", listOf("Daddy Yankee", "Feid", "Karol G")),
        g("bossa_nova", "Bossa Nova", "Bossa Nova", "sa", -22.9f, -43.2f, 1, 1.24f, "latin_pop", listOf("jazz", "samba"), "Rio de Janeiro nylon guitar and breezy jazz.", "Rio sahillerinden naylon gitar ve caz uyumu.", "Bossa Nova Classics", listOf("João Gilberto", "Tom Jobim", "Stan Getz")),
        g("samba", "Samba & MPB", "Samba & MPB", "sa", -15.5f, -47.5f, 1, 1.18f, "bossa_nova", listOf("bossa_nova"), "Vibrant Brazilian percussion and poetic songwriting.", "Brezilya perküsyonları ve şiirsel şarkı yazarlığı.", "Samba & MPB Classics", listOf("Caetano Veloso", "Gilberto Gil", "Seu Jorge")),
        g("baile_funk", "Funk Carioca (Baile)", "Baile Funk", "sa", -21.0f, -45.0f, 2, 1.26f, "samba", listOf("phonk"), "Raw Rio favela bass and hypnotic percussion.", "Rio favela basları ve hipnotik perküsyon.", "Baile Funk Hits", listOf("Anitta", "MC Kevin o Chris", "DJonga")),
        g("salsa", "Salsa & Timba", "Salsa & Timba", "sa", 3.4f, -76.5f, 2, 1.12f, "latin_pop", listOf("cumbia"), "Fiery brass sections, piano montunos and clave.", "Ateşli nefesliler, piyano montuno ve clave.", "Salsa Classics", listOf("Marc Anthony", "Willie Colón", "Fania All-Stars")),
        g("cumbia", "Cumbia", "Cumbia", "sa", 8.5f, -74.0f, 2, 1.10f, "latin_pop", listOf("salsa"), "Accordion grooves and Colombian-Andean rhythm.", "Akordeon groove'ları ve Kolombiya dans ritmi.", "Cumbia Essentials", listOf("Los Ángeles Azules", "Bomba Estéreo")),
        g("tango", "Argentine Tango", "Arjantin Tangosu", "sa", -34.6f, -58.4f, 1, 1.06f, "latin_pop", emptyList(), "Bandoneon passion from Buenos Aires.", "Buenos Aires'ten bandoneon tutkusu.", "Argentine Tango Classics", listOf("Astor Piazzolla", "Carlos Gardel", "Gotan Project")),
        g("rock_espanol", "Rock en Español", "İspanyolca Rock", "sa", -33.4f, -70.6f, 2, 1.08f, "tango", listOf("alt_rock"), "Iconic South American stadium rock and new wave.", "Güney Amerika'nın efsanevi rock sahnesi.", "Rock en Español Classics", listOf("Soda Stereo", "Charly García", "Los Prisioneros")),
        g("latin_trap", "Latin Trap", "Latin Trap", "sa", -18.0f, -66.0f, 2, 1.18f, "reggaeton", listOf("trap"), "Dark 808s with Spanish street flows.", "Karanlık 808'ler ve İspanyolca trap akışı.", "Latin Trap Hits", listOf("Eladio Carrión", "Duki", "Myke Towers")),
        g("bachata", "Bachata", "Bachata", "sa", 9.0f, -66.0f, 2, 1.02f, "salsa", emptyList(), "Romantic requinto guitars and syncopated bongo.", "Romantik gitarlar ve senkoplu bongo ritmi.", "Bachata Hits", listOf("Romeo Santos", "Aventura", "Prince Royce")),

        // --- MAINLAND EUROPE (18) ---
        g("eu_electronic", "European Electronic", "Avrupa Elektronik", "eu", 49.0f, 9.5f, 0, 1.50f, null, listOf("berlin_techno", "french_house"), "Berlin, Paris & Amsterdam electronic clubs.", "Berlin, Paris ve Amsterdam kulüp kültürünün merkezi.", "European Electronic Hits", listOf("Daft Punk", "Paul Kalkbrenner", "Justice")),
        g("french_house", "French House & Touch", "French House", "eu", 48.8f, 2.3f, 1, 1.28f, "eu_electronic", listOf("chicago_house", "disco"), "Filtered disco samples and shimmering Parisian synths.", "Filtreli disko sample'ları ve Paris synth dokunuşu.", "French House Classics", listOf("Daft Punk", "Justice", "Modjo")),
        g("berlin_techno", "Berlin Techno", "Berlin Tekno", "eu", 52.5f, 13.4f, 1, 1.32f, "eu_electronic", listOf("detroit_techno", "minimal_techno"), "Relentless warehouse kick drums and hypnotic acid.", "Durmaksızın vuran kick'ler ve hipnotik asit.", "Berlin Techno Essentials", listOf("Charlotte de Witte", "Ben Klock", "Amelie Lens")),
        g("minimal_techno", "Minimal Techno", "Minimal Tekno", "eu", 50.9f, 6.9f, 2, 1.04f, "berlin_techno", listOf("deep_house"), "Stripped-back micro-percussion and subtle tension.", "Sadeleştirilmiş mikro perküsyon ve ince gerilim.", "Minimal Techno", listOf("Richie Hawtin", "Ricardo Villalobos")),
        g("trance", "Trance & Euro Trance", "Trance", "eu", 52.3f, 4.9f, 1, 1.18f, "eu_electronic", listOf("psytrance"), "Uplifting arpeggios and euphoric Dutch stadium drops.", "Yükselen arpejler ve coşkulu Hollanda kulüp atmosferi.", "Classic Trance Anthems", listOf("Armin van Buuren", "Tiësto", "Above & Beyond")),
        g("hardstyle", "Hardstyle & Gabber", "Hardstyle", "eu", 51.6f, 5.3f, 2, 1.06f, "trance", emptyList(), "Distorted reverse bass and 150 BPM festival kicks.", "150 BPM sert reverse bas ve festival enerjisi.", "Hardstyle Essentials", listOf("Headhunterz", "Wildstylez", "Sub Zero Project")),
        g("italo_disco", "Italo Disco", "Italo Disco", "eu", 45.4f, 9.2f, 2, 1.05f, "french_house", listOf("synthwave"), "1980s Italian analog arpeggios and vocoders.", "80'ler İtalya'sından analog arpej ve vokoderler.", "Italo Disco Classics", listOf("Giorgio Moroder", "Gazebo", "Savage")),
        g("krautrock", "Krautrock", "Krautrock", "eu", 51.2f, 6.8f, 2, 0.96f, "eu_electronic", listOf("post_rock", "psych_rock"), "Hypnotic motorik beats and 70s German synth space.", "Hipnotik motorik ritimler ve 70'ler Alman synth uzayı.", "Krautrock Essentials", listOf("Can", "Neu!", "Kraftwerk")),
        g("industrial_ebm", "Industrial & EBM", "Endüstriyel & EBM", "eu", 50.8f, 4.3f, 2, 0.98f, "berlin_techno", listOf("darkwave"), "Metallic percussion and Belgian-German body music.", "Metalik perküsyon ve sert elektronik vücut ritmi.", "EBM & Industrial Classics", listOf("Front 242", "Nitzer Ebb", "Rammstein")),
        g("eurodance", "90s Eurodance", "90'lar Eurodance", "eu", 48.1f, 11.5f, 2, 1.12f, "trance", emptyList(), "High-BPM 90s club hooks and uplifting synths.", "90'ların yüksek tempolu kulüp klasikleri.", "90s Eurodance Hits", listOf("Corona", "Haddaway", "La Bouche")),
        g("chanson", "French Chanson", "Fransız Şanson", "eu", 46.8f, 2.5f, 2, 1.04f, "french_house", emptyList(), "Poetic Parisian vocals, accordion and timeless charm.", "Şiirsel Paris vokalleri ve zarif düzenlemeler.", "French Chanson Classics", listOf("Édith Piaf", "Charles Aznavour", "Stromae")),
        g("flamenco", "Flamenco", "Flamenko", "eu", 37.4f, -5.9f, 1, 1.10f, "eu_electronic", listOf("fado"), "Andalusian acoustic guitar, palmas and passionate cante.", "Endülüs gitarı, palmas ve tutkulu vokal.", "Flamenco Essentials", listOf("Paco de Lucía", "Camarón de la Isla", "Rosalía")),
        g("fado", "Fado", "Fado", "eu", 38.7f, -8.5f, 2, 0.94f, "flamenco", emptyList(), "Lisbon's soulful portuguese guitar and saudade.", "Lizbon'un hüzünlü Portekiz gitarı ve saudade ruhu.", "Portuguese Fado Classics", listOf("Amália Rodrigues", "Mariza")),
        g("classical_baroque", "Classical & Baroque", "Klasik & Barok", "eu", 48.2f, 16.3f, 1, 1.28f, "eu_electronic", listOf("opera"), "Vienna & Leipzig symphonies, piano concertos and strings.", "Viyana senfonileri, piyano konçertoları ve yaylılar.", "Classical Masterpieces", listOf("Ludovico Einaudi", "Max Richter", "Mozart")),
        g("opera", "Opera", "Opera", "eu", 43.7f, 11.2f, 2, 0.92f, "classical_baroque", emptyList(), "Grand Italian arias and soaring soprano drama.", "Büyük İtalyan aryaları ve dramatik vokaller.", "Famous Opera Arias", listOf("Luciano Pavarotti", "Maria Callas")),
        g("balkan_brass", "Balkan Brass & Gypsy", "Balkan & Çingene", "eu", 44.8f, 20.4f, 2, 0.98f, "classical_baroque", emptyList(), "Explosive Balkan trumpets, tuba and wild wedding tempo.", "Coşkulu Balkan trompetleri ve kıvrak ritimler.", "Balkan Brass Classics", listOf("Goran Bregović", "Boban Marković", "Fanfare Ciocărlia")),
        g("gypsy_jazz", "Gypsy Jazz (Manouche)", "Manouche Caz", "eu", 48.6f, 3.2f, 2, 0.92f, "chanson", listOf("jazz"), "Fast acoustic swing guitars in Django's footsteps.", "Django ekolünde hızlı akustik swing gitarlar.", "Gypsy Jazz Essentials", listOf("Django Reinhardt", "Rosenberg Trio")),
        g("post_rock", "European Post-Rock", "Post-Rock", "eu", 50.8f, 4.9f, 2, 1.06f, "krautrock", listOf("icelandic_post_rock", "shoegaze"), "Cinematic crescendos, tremolo guitars and wordless epics.", "Sinematik yükselişler ve sözsüz gitar destanları.", "Post-Rock Essentials", listOf("Mogwai", "Explosions in the Sky", "Godspeed You! Black Emperor")),

        // --- SCANDINAVIA & ICELAND (10) ---
        g("nordic_metal", "Nordic Metal", "İskandinav Metal", "scand", 63.0f, 16.0f, 0, 1.32f, null, listOf("black_metal", "melodeath"), "Heavy riffing and icy atmosphere from Sweden, Norway & Finland.", "İsveç, Norveç ve Finlandiya'nın soğuk ve sert metal sahnesi.", "Scandinavian Metal Essentials", listOf("In Flames", "Opeth", "Nightwish")),
        g("melodeath", "Melodic Death Metal", "Melodik Death Metal", "scand", 57.7f, 11.9f, 1, 1.15f, "nordic_metal", listOf("nordic_metal"), "Gothenburg twin-guitar harmonies and ferocious speed.", "Göteborg ikili gitar armonileri ve yüksek hız.", "Gothenburg Melodic Death Metal", listOf("In Flames", "Dark Tranquillity", "At The Gates")),
        g("black_metal", "Norwegian Black Metal", "Norveç Black Metal", "scand", 60.4f, 6.2f, 1, 1.12f, "nordic_metal", listOf("blackgaze"), "Tremolo-picked frostbitten riffs and blast beats.", "Buz gibi tremolo riffler ve blast beat davullar.", "Norwegian Black Metal", listOf("Mayhem", "Emperor", "Burzum")),
        g("viking_folk_metal", "Viking & Folk Metal", "Viking & Folk Metal", "scand", 62.5f, 25.0f, 2, 1.02f, "nordic_metal", emptyList(), "Nordic folk flutes, choirs and heavy anthems.", "İskandinav halk ezgileri ve epik metal koroları.", "Viking Folk Metal", listOf("Amon Amarth", "Ensiferum", "Wardruna")),
        g("nordic_pop", "Nordic Synth & Pop", "İskandinav Pop", "scand", 59.3f, 18.0f, 1, 1.24f, "nordic_metal", listOf("synth_pop"), "Crystal-clear Stockholm pop hooks and electropop.", "Kristal netliğinde Stockholm pop ve elektropop.", "Scandinavian Pop Hits", listOf("Robyn", "ABBA", "Zara Larsson")),
        g("scandi_indie", "Scandinavian Indie", "İskandinav Indie", "scand", 59.9f, 10.7f, 2, 1.04f, "nordic_pop", listOf("dream_pop"), "Warm acoustic indie folk and dreamy Nordic vocals.", "Sıcak akustik indie folk ve kuzey vokalleri.", "Nordic Indie Folk", listOf("José González", "First Aid Kit", "Kings of Convenience")),
        g("nordic_dream_pop", "Nordic Dream Pop", "Kuzey Dream Pop", "scand", 64.5f, 20.5f, 2, 1.00f, "nordic_pop", listOf("shoegaze"), "Shimmering midnight-sun synths and airy vocals.", "Geceyarısı güneşi gibi parlayan synth'ler.", "Dream Pop Essentials", listOf("M83", "Beach House", "AURORA")),
        g("psytrance", "Psytrance & Progressive", "Psytrance", "scand", 56.2f, 13.5f, 2, 1.02f, "nordic_pop", listOf("trance"), "Rolling 142 BPM basslines and hypnotic acid spirals.", "Hipnotik bas yürüyüşleri ve psikedelik arpejler.", "Psytrance Essentials", listOf("Infected Mushroom", "Astrix", "Vini Vici")),
        g("icelandic_post_rock", "Icelandic Post-Rock", "İzlanda Post-Rock", "iceland", 64.1f, -21.8f, 0, 1.08f, null, listOf("post_rock", "ambient"), "Glacial strings, bowed guitars and ethereal falsetto.", "Buzul yaylılar, yaylı gitar ve uhrevi vokaller.", "Icelandic Post-Rock", listOf("Sigur Rós", "Ólafur Arnalds", "Björk")),
        g("icelandic_folk", "Nordic Ambient Folk", "Kuzey Ambient Folk", "iceland", 65.5f, -18.0f, 1, 0.88f, "icelandic_post_rock", emptyList(), "Felt piano, cello and volcanic winter stillness.", "Keçe piyano, çello ve kuzey kışının dinginliği.", "Nordic Ambient Piano", listOf("Ólafur Arnalds", "Nils Frahm", "Agnes Obel")),

        // --- AFRICA & MADAGASCAR (10) ---
        g("afrobeats", "Afrobeats", "Afrobeats", "africa", 6.5f, 3.4f, 0, 1.48f, null, listOf("amapiano", "dancehall"), "Lagos & Accra infectious percussion and sunny melodies.", "Lagos ve Akra'dan bulaşıcı perküsyon ve güneşli melodiler.", "Afrobeats Hits", listOf("Burna Boy", "Wizkid", "Tems")),
        g("amapiano", "Amapiano", "Amapiano", "africa", -26.2f, 28.0f, 1, 1.38f, "afrobeats", listOf("deep_house"), "South African log drums, soulful keys and groove.", "Güney Afrika log davulları ve derin piyano groove'u.", "Amapiano Hits", listOf("Kabza De Small", "Tyla", "Uncle Waffles")),
        g("highlife", "Highlife", "Highlife", "africa", 5.6f, -0.2f, 2, 0.96f, "afrobeats", emptyList(), "Golden West African brass and sparkling guitar.", "Altın çağ Batı Afrika nefeslileri ve gitarları.", "Ghanaian Highlife Classics", listOf("E.T. Mensah", "Osibisa")),
        g("afrobeat_classic", "Classic Afrobeat", "Klasik Afrobeat", "africa", 7.4f, 5.2f, 2, 1.05f, "afrobeats", listOf("funk"), "Polyrhythmic horns and hypnotic funk grooves.", "Poliritmik nefesliler ve hipnotik funk.", "Fela Kuti Afrobeat", listOf("Fela Kuti", "Tony Allen", "Seun Kuti")),
        g("ethio_jazz", "Ethio-Jazz", "Etiyo-Caz", "africa", 9.0f, 38.7f, 1, 1.04f, "afrobeats", listOf("jazz"), "Addis Ababa minor scales, organ and brass mystique.", "Addis Ababa minör gamları, org ve caz gizemi.", "Ethio-Jazz Classics", listOf("Mulatu Astatke", "Hailu Mergia")),
        g("desert_blues", "Desert Blues (Tuareg)", "Çöl Blues (Tuareg)", "africa", 17.5f, -3.5f, 1, 1.06f, "afrobeats", listOf("blues"), "Hypnotic Saharan guitar trance around desert fires.", "Sahra çöllerinden hipnotik gitar transı.", "Tuareg Desert Blues", listOf("Tinariwen", "Mdou Moctar", "Bombino")),
        g("rai", "Raï", "Raï", "africa", 35.6f, -0.6f, 2, 1.02f, "desert_blues", listOf("arabic_pop"), "Algerian synth-brass folk fusion with North African soul.", "Cezayir çıkışlı Kuzey Afrika halk-pop sentezi.", "Classic Rai Hits", listOf("Cheb Khaled", "Cheb Mami", "Rachid Taha")),
        g("gnawa", "Gnawa", "Gnawa", "africa", 31.5f, -8.0f, 2, 0.92f, "desert_blues", emptyList(), "Moroccan guembri bass and trance krakeb castanets.", "Fas çıkışlı guembri bası ve hipnotik ritimler.", "Moroccan Gnawa", listOf("Maalem Mahmoud Guinia")),
        g("soukous", "Soukous & Rumba", "Soukous & Rumba", "africa", -4.3f, 15.3f, 2, 0.96f, "afrobeats", emptyList(), "Congolese interlocking clean guitars and joyful dance.", "Kongo'dan neşeli çok katmanlı gitar ritimleri.", "Congolese Rumba Soukous", listOf("Franco", "Papa Wemba", "Koffi Olomide")),
        g("salegy", "Malagasy Salegy", "Madagaskar Salegy", "madagascar", -18.9f, 47.5f, 0, 0.86f, null, listOf("afrobeats"), "Rapid 6/8 Madagascar accordion and acoustic dance.", "Madagaskar'ın hızlı 6/8'lik akordeon ve dans müziği.", "Madagascar Salegy", listOf("Jaojoby", "D'Gary")),

        // --- MIDDLE EAST (6) ---
        g("arabic_pop", "Arabic Pop", "Arapça Pop", "me", 25.0f, 45.0f, 0, 1.24f, null, listOf("rai", "dabke"), "Modern Levantine and Gulf pop fusing oud with beats.", "Ud ve modern ritimleri buluşturan Arapça pop.", "Arabic Pop Hits", listOf("Amr Diab", "Nancy Ajram", "Fairuz")),
        g("dabke", "Dabke & Levantine", "Dabke", "me", 33.8f, 36.2f, 1, 1.06f, "arabic_pop", emptyList(), "Driving Levantine mijwiz synths and circle-dance drums.", "Coşkulu Levant ritimleri ve elektronik dabke.", "Dabke Dance Hits", listOf("Omar Souleyman", "47SOUL")),
        g("persian_trad", "Persian Classical & Pop", "Fars Klasik & Pop", "me", 32.6f, 51.6f, 1, 1.05f, "arabic_pop", emptyList(), "Setar, tar and poetic Persian melodic modes.", "Setar, tar ve şiirsel Fars makamları.", "Persian Traditional & Pop", listOf("Mohammad Reza Shajarian", "Mohsen Namjoo")),
        g("oud_instrumental", "Oud & Maqam", "Ud & Makam", "me", 29.0f, 42.0f, 2, 0.92f, "arabic_pop", listOf("turkish_fasil"), "Virtuosic Middle Eastern oud improvisations.", "Ortadoğu ud doğaçlamaları ve makamlar.", "Oud Instrumental", listOf("Anouar Brahem", "Le Trio Joubran")),
        g("levant_psych", "Levantine Psych", "Levant Saykodelik", "me", 31.9f, 36.0f, 2, 0.94f, "dabke", listOf("turkish_psych"), "Fuzzy guitars woven into Arabesque quarter-tones.", "Çeyrek tonlu Arapça ezgiler ve fuzzy gitarlar.", "Middle Eastern Psychedelic", listOf("Al-Qasar", "TootArd")),
        g("khaleeji", "Khaleeji", "Khaleeji", "me", 24.4f, 54.4f, 2, 0.95f, "arabic_pop", emptyList(), "Gulf coastal rhythms, oud and celebratory percussion.", "Körfez kıyılarının kendine özgü ritimleri.", "Khaleeji Hits", listOf("Rashed Al Majid", "Hussain Al Jassmi")),

        // --- RUSSIA & EURASIA (6) ---
        g("ru_post_punk", "Russian Post-Punk / Doomer", "Rus Post-Punk", "russia", 55.7f, 37.6f, 0, 1.24f, null, listOf("post_punk", "darkwave"), "Bleak snowy basslines and lo-fi Eastern European reverb.", "Karlı sokaklardan yankılı baslar ve lo-fi atmosfer.", "Russian Post-Punk Doomer", listOf("Molchat Doma", "Kino", "Buerak")),
        g("hardbass", "Hardbass", "Hardbass", "russia", 59.9f, 30.3f, 1, 1.05f, "ru_post_punk", listOf("hardstyle"), "150 BPM pumping donk basslines from St. Petersburg.", "150 BPM enerjik donk basları.", "Russian Hardbass", listOf("DJ Blyatman", "XS Project")),
        g("sovietwave", "Sovietwave", "Sovietwave", "russia", 56.8f, 60.6f, 2, 0.98f, "ru_post_punk", listOf("synthwave"), "Nostalgic 80s analog synths and cosmonaut warmth.", "80'ler nostaljisi ve kozmonot synth dokusu.", "Sovietwave Synth", listOf("Elektronika 302", "Artek Elektronika")),
        g("slavic_folk", "Slavic & Eurasian Folk", "Slav & Avrasya Halk", "russia", 53.0f, 50.0f, 2, 0.92f, "ru_post_punk", emptyList(), "Balalaika, throat singing and vast steppe harmonies.", "Balalayka ve Avrasya bozkır ezgileri.", "Slavic Folk Music", listOf("Otava Yo", "Theodor Bastard")),
        g("ru_classical", "Russian Romantic Classical", "Rus Klasik Müziği", "russia", 58.0f, 40.0f, 1, 1.06f, "ru_post_punk", listOf("classical_baroque"), "Dramatic piano concertos and sweeping ballet suites.", "Dramatik piyano konçertoları ve bale süitleri.", "Tchaikovsky Rachmaninoff Classics", listOf("Tchaikovsky", "Rachmaninoff", "Prokofiev")),
        g("dark_electro_eu", "Eastern Dark Electro", "Doğu Dark Elektro", "russia", 54.0f, 92.0f, 2, 0.90f, "ru_post_punk", listOf("industrial_ebm"), "Cold witch-house and Siberian synthwave.", "Soğuk witch-house ve Sibirya synthwave'i.", "Witch House Dark Electro", listOf("IC3PEAK", "Crystal Castles")),

        // --- INDIA & SOUTH ASIA (6) ---
        g("bollywood", "Bollywood", "Bollywood", "india", 19.0f, 72.8f, 0, 1.42f, null, listOf("indian_indie", "bhangra"), "Lush cinematic Mumbai orchestration and vibrant vocals.", "Görkemli Mumbai orkestrasyonları ve canlı vokaller.", "Bollywood Essentials", listOf("Arijit Singh", "A.R. Rahman", "Shreya Ghoshal")),
        g("hindustani", "Hindustani Classical", "Hindustani Klasik", "india", 26.8f, 80.9f, 1, 1.04f, "bollywood", listOf("carnatic"), "Sitar, tabla and meditative raga improvisations.", "Sitar, tabla ve derin raga doğaçlamaları.", "Hindustani Classical Raga", listOf("Ravi Shankar", "Zakir Hussain")),
        g("carnatic", "Carnatic", "Karnatik Müzik", "india", 13.0f, 80.2f, 2, 0.92f, "hindustani", emptyList(), "South Indian intricate rhythm cycles and violin.", "Güney Hindistan'ın karmaşık ritim döngüleri.", "Carnatic Classical", listOf("M.S. Subbulakshmi", "L. Subramaniam")),
        g("bhangra", "Bhangra & Punjabi", "Bhangra & Pencap", "india", 30.9f, 75.8f, 1, 1.18f, "bollywood", listOf("hiphop"), "Thunderous dhol drums and modern Punjabi pop-rap.", "Güçlü dhol davulları ve modern Pencap pop-rap.", "Punjabi Bhangra Hits", listOf("Diljit Dosanjh", "Sidhu Moose Wala", "AP Dhillon")),
        g("indian_indie", "Indian Indie", "Hint Indie", "india", 12.9f, 77.6f, 2, 1.02f, "bollywood", listOf("indie_rock"), "Acoustic singer-songwriters and Bengaluru alt-pop.", "Akustik söz yazarları ve modern Hint alternatif.", "Indian Indie Essentials", listOf("Prateek Kuhad", "When Chai Met Toast", "The Local Train")),
        g("qawwali", "Qawwali Sufi", "Kavvali Sufi", "india", 28.6f, 77.2f, 2, 0.98f, "hindustani", emptyList(), "Ecstatic Sufi devotional harmonies and harmonium.", "Coşkulu Sufi ilahileri ve harmonium.", "Qawwali Classics", listOf("Nusrat Fateh Ali Khan", "Abida Parveen")),

        // --- CHINA & EAST ASIA (5) ---
        g("mandopop", "Mandopop", "Mandopop", "east_asia", 31.2f, 121.4f, 0, 1.28f, null, listOf("cantopop", "kpop"), "Lush Mandarin ballads and modern C-Pop hits.", "Duygusal Mandarin baladları ve modern C-Pop.", "Mandopop Hits", listOf("Jay Chou", "Eason Chan", "JJ Lin")),
        g("cantopop", "Cantopop", "Cantopop", "east_asia", 22.3f, 114.1f, 1, 1.10f, "mandopop", listOf("city_pop"), "Golden Hong Kong 80s-90s cinema ballads and pop.", "Hong Kong altın çağ baladları ve pop klasikleri.", "Cantopop Classics", listOf("Leslie Cheung", "Beyond", "Faye Wong")),
        g("guofeng", "Guofeng (Chinese Trad)", "Guofeng", "east_asia", 34.2f, 108.9f, 2, 0.96f, "mandopop", emptyList(), "Guzheng, erhu and bamboo flute fused with pop.", "Guzheng, erhu ve bambu flütün modern pop sentezi.", "Guofeng Chinese Style", listOf("Hua Chenyu", "Sa Dingding")),
        g("chinese_rock", "Chinese Rock", "Çin Rock", "east_asia", 39.9f, 116.4f, 2, 0.94f, "mandopop", listOf("post_rock"), "Beijing underground post-punk and soaring rock.", "Pekin yeraltı post-punk ve rock sahnesi.", "Chinese Indie Rock", listOf("Omnipotent Youth Society", "Cui Jian")),
        g("taiwan_indie", "Taiwanese Indie", "Tayvan Indie", "east_asia", 25.0f, 116.0f, 2, 0.98f, "mandopop", listOf("dream_pop"), "Breezy synth-pop and Taipei indie bands.", "Taipei'den ferah synth-pop ve indie gruplar.", "Taiwan Indie Essentials", listOf("Sunset Rollercoaster", "No Party For Cao Dong")),

        // --- KOREAN PENINSULA (5) ---
        g("kpop", "K-Pop", "K-Pop", "korea", 37.5f, 127.0f, 0, 1.62f, null, listOf("k_rnb", "jpop"), "Precision choreography, genre-bending hooks and Seoul energy.", "Seul'den yüksek prodüksiyonlu pop fenomeni.", "K-Pop Hits", listOf("BTS", "BLACKPINK", "NewJeans")),
        g("k_hiphop", "K-Hip-Hop", "K-Hip-Hop", "korea", 37.4f, 126.7f, 1, 1.18f, "kpop", listOf("hiphop"), "Sharp Korean boom-bap, trap and Show Me The Money flows.", "Keskin Korece rap ve modern trap.", "K-Hip-Hop Essentials", listOf("Epik High", "Jay Park", "Zico")),
        g("k_rnb", "K-R&B", "K-R&B", "korea", 36.3f, 127.4f, 1, 1.20f, "kpop", listOf("neo_soul", "pop_rnb"), "Velvety late-night Seoul R&B vocals.", "Gece yarısı Seul R&B vokalleri.", "K-R&B Essentials", listOf("DEAN", "Crush", "Heize")),
        g("k_indie", "K-Indie", "K-Indie", "korea", 35.1f, 128.5f, 2, 1.06f, "kpop", listOf("indie_rock"), "Warm Hongdae guitars and cinematic Korean indie.", "Hongdae sokaklarından sıcak indie gitarlar.", "K-Indie Essentials", listOf("HYUKOH", "The Black Skirts", "Wave to Earth")),
        g("trot", "Korean Trot", "Kore Trot", "korea", 35.8f, 127.0f, 2, 0.90f, "kpop", emptyList(), "Classic upbeat Korean folk-pop vocals.", "Kore'nin köklü hareketli halk-pop müziği.", "Korean Trot Classics", listOf("Lim Young-woong", "Jang Yoon-jeong")),

        // --- JAPAN (9) ---
        g("jpop", "J-Pop", "J-Pop", "japan", 35.6f, 139.7f, 0, 1.50f, null, listOf("city_pop", "anime_ost"), "Tokyo's kaleidoscopic pop hooks and bright harmony.", "Tokyo'nun renkli pop melodileri ve zengin armonileri.", "J-Pop Hits", listOf("YOASOBI", "Kenshi Yonezu", "Hikaru Utada")),
        g("city_pop", "City Pop", "City Pop", "japan", 35.8f, 138.8f, 1, 1.34f, "jpop", listOf("synthwave", "vaporwave"), "80s Tokyo neon nights, funk bass and yacht-rock sparkle.", "80'ler Tokyo geceleri, funk bas ve parlak synth'ler.", "Japanese City Pop Classics", listOf("Tatsuro Yamashita", "Mariya Takeuchi", "Anri")),
        g("jrock", "J-Rock", "J-Rock", "japan", 34.7f, 135.5f, 1, 1.28f, "jpop", listOf("anime_ost", "math_rock_jp"), "Frenetic guitar riffs and emotional Japanese rock.", "Hızlı gitar riffleri ve duygulu Japon rock'ı.", "J-Rock Essentials", listOf("ONE OK ROCK", "Asian Kung-Fu Generation", "King Gnu")),
        g("anime_ost", "Anime OST", "Anime Müzikleri", "japan", 36.2f, 137.5f, 1, 1.36f, "jpop", listOf("jrock"), "Epic orchestral themes and unforgettable anime openings.", "Epik orkestra temaları ve unutulmaz anime açılışları.", "Best Anime Openings OST", listOf("LiSA", "Hiroyuki Sawano", "Joe Hisaishi")),
        g("shibuya_kei", "Shibuya-Kei", "Shibuya-Kei", "japan", 35.65f, 139.65f, 2, 0.98f, "city_pop", listOf("bossa_nova"), "90s Tokyo cut-and-paste lounge, bossa and French pop.", "90'lar Tokyo'sundan bossa ve lounge kolajı.", "Shibuya-Kei Classics", listOf("Cornelius", "Pizzicato Five", "Lamp")),
        g("visual_kei", "Visual Kei", "Visual Kei", "japan", 38.2f, 140.8f, 2, 0.94f, "jrock", listOf("gothic_rock"), "Theatrical glam-metal solos and gothic Tokyo drama.", "Teatral glam-metal soloları ve gotik Japon rock.", "Visual Kei Classics", listOf("X JAPAN", "DIR EN GREY", "The GazettE")),
        g("jp_jazz_fusion", "Japanese Jazz Fusion", "Japon Caz Füzyon", "japan", 35.4f, 136.8f, 2, 1.06f, "city_pop", listOf("jazz", "funk"), "Virtuosic Tokyo 70s-80s bass, keys and guitar.", "Virtüöz bas, klavye ve gitar füzyonu.", "Japanese Jazz Fusion", listOf("Casiopea", "T-SQUARE", "Ryo Fukui")),
        g("math_rock_jp", "Japanese Math Rock", "Japon Math Rock", "japan", 35.0f, 135.7f, 2, 0.98f, "jrock", listOf("midwest_emo"), "Odd time signatures and sparkling finger-tapped riffs.", "Karmaşık ölçüler ve parlayan tappings gitarlar.", "Japanese Math Rock", listOf("toe", "tricot", "covet")),
        g("vocaloid", "Vocaloid & Denpa", "Vocaloid", "japan", 43.0f, 141.3f, 2, 1.08f, "jpop", listOf("hyperpop"), "Synthesized virtual voices and ultra-fast electronic hooks.", "Sanal vokal sentezleyicileri ve yüksek tempolu elektronik.", "Vocaloid Classics", listOf("Hatsune Miku", "DECO*27", "PinocchioP")),

        // --- SOUTHEAST ASIA (5) ---
        g("sea_pop", "Southeast Asian Pop", "Güneydoğu Asya Pop", "se_asia", 13.7f, 100.5f, 0, 1.18f, null, listOf("indonesian_indie"), "Manila, Bangkok and Jakarta modern pop-soul waves.", "Manila, Bangkok ve Cakarta'nın modern pop-soul dalgası.", "Southeast Asia Pop Hits", listOf("NIKI", "Rich Brian", "Ben&Ben")),
        g("indonesian_indie", "Indonesian Indie", "Endonezya Indie", "se_asia", -6.2f, 106.8f, 1, 1.04f, "sea_pop", listOf("city_pop"), "Warm Jakarta city-pop, dream-pop and folk.", "Cakarta'dan sıcak city-pop ve dream-pop.", "Indonesian Indie Essentials", listOf("Hindia", "Reality Club", "Pamungkas")),
        g("dangdut", "Dangdut", "Dangdut", "se_asia", -7.2f, 112.7f, 2, 0.94f, "indonesian_indie", emptyList(), "Infectious Indonesian tabla-drum and flute dance.", "Endonezya'nın tabla ve flütlü dans müziği.", "Dangdut Hits", listOf("Rhoma Irama", "Via Vallen")),
        g("thai_funk", "Thai Molam & Luk Thung", "Tayland Funk (Molam)", "se_asia", 16.4f, 102.8f, 2, 0.92f, "sea_pop", listOf("funk"), "Hypnotic khaen mouth-organ and psychedelic Thai groove.", "Psikedelik Tayland funk'ı ve geleneksel ezgiler.", "Thai Molam Funk", listOf("Khruangbin", "Paradise Bangkok Molam")),
        g("opm_rock", "Pinoy Rock / OPM", "Filipin Rock (OPM)", "se_asia", 14.5f, 121.0f, 2, 1.00f, "sea_pop", listOf("indie_rock"), "Heartfelt Manila alternative rock and acoustic ballads.", "Manila'nın içten alternatif rock klasikleri.", "OPM Rock Classics", listOf("Eraserheads", "IV Of Spades")),

        // --- AUSTRALIA & NEW ZEALAND (5) ---
        g("aussie_psych", "Aussie Psych & Indie", "Avustralya Saykodelik", "oceania", -31.9f, 115.8f, 0, 1.24f, null, listOf("shoegaze", "psych_rock"), "Sun-drenched Perth & Melbourne psychedelic rock.", "Perth ve Melbourne'den güneşli saykodelik rock.", "Australian Psychedelic Rock", listOf("Tame Impala", "King Gizzard", "Pond")),
        g("aussie_indie", "Australian Indie & Electro", "Avustralya Indie", "oceania", -37.8f, 144.9f, 1, 1.14f, "aussie_psych", listOf("indie_rock"), "Vibrant Melbourne indie rock and festival electronic.", "Melbourne indie ve elektronik festival sahnesi.", "Australian Indie Hits", listOf("RÜFÜS DU SOL", "Empire of the Sun", "Courtney Barnett")),
        g("pub_rock", "Aussie Pub Rock", "Avustralya Pub Rock", "oceania", -33.8f, 151.2f, 2, 1.02f, "aussie_psych", listOf("uk_rock"), "High-voltage Sydney hard rock riffs.", "Sidney'den yüksek voltajlı hard rock riffleri.", "Australian Pub Rock Classics", listOf("AC/DC", "INXS", "Midnight Oil")),
        g("outback_folk", "Outback Folk & Indigenous", "Avustralya Folk", "oceania", -23.7f, 133.8f, 2, 0.88f, "aussie_psych", emptyList(), "Didgeridoo resonance and acoustic desert stories.", "Didgeridoo tınıları ve çöl halk hikâyeleri.", "Australian Indigenous Folk", listOf("Gurrumul", "Midnight Oil")),
        g("kiwi_indie", "Kiwi Indie & Dream Pop", "Yeni Zelanda Indie", "nz", -41.3f, 174.7f, 0, 1.00f, null, listOf("shoegaze", "aussie_indie"), "Dunedin jangle guitars and dreamy Auckland pop.", "Dunedin gitarları ve rüya gibi Yeni Zelanda popu.", "New Zealand Indie", listOf("Lorde", "Unknown Mortal Orchestra", "The Clean")),

        // --- ATLANTIS: BORDERLESS / DIGITAL / EXPERIMENTAL (12) ---
        g("atlantis_hub", "Digital & Borderless", "Dijital & Sınırsız", "atlantis", 25.0f, -40.0f, 0, 1.44f, null, listOf("synthwave", "lofi"), "Borderless internet-born, ambient and futuristic genres.", "Ülke sınırlarını aşan internet, ambient ve gelecekçi türler.", "Electronic Ambient Chill", listOf("M83", "Tycho", "Boards of Canada")),
        g("synthwave", "Synthwave & Retrowave", "Synthwave", "atlantis", 29.0f, -43.0f, 1, 1.32f, "atlantis_hub", listOf("city_pop", "darkwave"), "1980s neon highways, gated drums and analog leads.", "80'ler neon otoyolları ve analog synth soloları.", "Synthwave Retrowave Classics", listOf("Kavinsky", "The Midnight", "Timecop1983")),
        g("lofi", "Lo-Fi Beats", "Lo-Fi Beats", "atlantis", 21.0f, -37.0f, 1, 1.36f, "atlantis_hub", listOf("chillwave", "ambient"), "Dusty vinyl crackle, mellow Rhodes and study warmth.", "Plak çıtırtısı, yumuşak Rhodes ve odaklanma ritimleri.", "Lofi Hip Hop Beats", listOf("Nujabes", "J Dilla", "Jinsang")),
        g("vaporwave", "Vaporwave", "Vaporwave", "atlantis", 27.5f, -35.5f, 2, 1.06f, "synthwave", listOf("city_pop"), "Slowed 80s mall muzak and surreal nostalgia.", "Yavaşlatılmış 80'ler nostaljisi ve sürreal yankı.", "Vaporwave Classics", listOf("MACINTOSH PLUS", "SAINT PEPSI", "2814")),
        g("chillwave", "Chillwave", "Chillwave", "atlantis", 22.5f, -44.5f, 2, 1.04f, "lofi", listOf("dream_pop"), "Sun-bleached cassette synths and summer haze.", "Güneşte solmuş kaset synth'leri ve yaz esintisi.", "Chillwave Essentials", listOf("Washed Out", "Toro y Moi", "Neon Indian")),
        g("hyperpop", "Hyperpop & Glitchcore", "Hyperpop", "atlantis", 30.5f, -38.5f, 1, 1.18f, "atlantis_hub", listOf("vocaloid"), "Maximalist pitched vocals, distorted bass and chaos.", "Maksimalist tiz vokaller ve yüksek enerjili elektronik.", "Hyperpop Essentials", listOf("100 gecs", "Charli xcx", "SOPHIE")),
        g("ambient", "Ambient & Space", "Ambient & Uzay", "atlantis", 19.0f, -41.5f, 1, 1.16f, "atlantis_hub", listOf("icelandic_post_rock"), "Weightless pads and cosmic drifting soundscapes.", "Ağırlıksız ses yüzeyleri ve kozmik atmosfer.", "Space Ambient Music", listOf("Brian Eno", "Aphex Twin", "Stars of the Lid")),
        g("dark_ambient", "Dark Ambient & Drone", "Karanlık Ambient", "atlantis", 18.2f, -38.0f, 2, 0.92f, "ambient", emptyList(), "Subterranean rumbles and eerie cinematic stillness.", "Derin uğultular ve tekinsiz sinematik sessizlik.", "Dark Ambient Drone", listOf("Lustmord", "Tim Hecker")),
        g("idm_glitch", "IDM & Glitch", "IDM & Glitch", "atlantis", 26.2f, -46.8f, 2, 1.04f, "atlantis_hub", listOf("breakcore"), "Intricate algorithmic rhythms and warm analog synth beauty.", "Karmaşık algoritmik ritimler ve sıcak synth dokuları.", "IDM Braindance Classics", listOf("Aphex Twin", "Boards of Canada", "Autechre")),
        g("breakcore", "Breakcore", "Breakcore", "atlantis", 28.2f, -33.2f, 2, 0.98f, "idm_glitch", listOf("dnb"), "Hyper-fast chopped breaks and frantic digital energy.", "Aşırı hızlı kesilmiş break'ler ve çılgın enerji.", "Breakcore Essentials", listOf("Venetian Snares", "Sewerslvt", "Machine Girl")),
        g("future_bass", "Future Bass", "Future Bass", "atlantis", 23.8f, -33.5f, 2, 1.12f, "atlantis_hub", listOf("hyperpop"), "Lush detuned saw chords and euphoric vocal drops.", "Geniş synth akorları ve coşkulu drop'lar.", "Future Bass Hits", listOf("Flume", "Illenium", "Porter Robinson")),
        g("chiptune", "Chiptune & VGM OST", "Chiptune & Oyun", "atlantis", 24.5f, -47.5f, 2, 1.04f, "atlantis_hub", listOf("synthwave"), "8-bit & 16-bit console melodies and retro pixel joy.", "8-bit ve 16-bit retro oyun konsolu melodileri.", "Chiptune Video Game Music", listOf("Toby Fox", "Disasterpeace", "C418")),

        // --- EXTRA CROSS-CONTINENTAL GEMS TO REACH 145+ ---
        g("dream_pop", "Dream Pop", "Dream Pop", "uk", 52.2f, -3.5f, 1, 1.24f, "shoegaze", listOf("shoegaze", "chillwave"), "Shimmering chorus guitars and weightless melodies.", "Parlayan chorus gitarları ve hafif melodiler.", "Dream Pop Classics", listOf("Cocteau Twins", "Beach House", "Cigarettes After Sex")),
        g("alt_rock", "Alternative Rock", "Alternatif Rock", "na", 41.2f, -96.5f, 1, 1.38f, "indie_rock", listOf("grunge", "uk_rock"), "90s-to-now boundary-pushing guitar anthems.", "90'lardan bugüne sınırları zorlayan gitar marşları.", "Alternative Rock Essentials", listOf("Foo Fighters", "Pixies", "Queens of the Stone Age")),
        g("psych_rock", "Psychedelic Rock", "Saykodelik Rock", "na", 36.8f, -120.0f, 2, 1.12f, "indie_rock", listOf("aussie_psych", "turkish_psych"), "Swirling phasers, sitar echoes and 60s expansion.", "Dönen phaser efektleri ve 60'lar saykodelisi.", "Psychedelic Rock Classics", listOf("Pink Floyd", "The Doors", "Jimi Hendrix")),
        g("disco", "Disco", "Disko", "na", 40.4f, -75.0f, 2, 1.22f, "soul_motown", listOf("french_house", "funk"), "70s mirrorball strings and four-on-the-floor joy.", "70'lerin disko topu yaylıları ve dans coşkusu.", "70s Disco Classics", listOf("Bee Gees", "Chic", "Donna Summer")),
        g("synth_pop", "Synth-Pop", "Synth-Pop", "uk", 51.9f, 0.8f, 1, 1.26f, "uk_rock", listOf("synthwave", "nordic_pop"), "Catchy 80s & modern electronic pop melodies.", "Akılda kalıcı 80'ler ve modern elektronik pop.", "80s Synth-Pop Classics", listOf("Depeche Mode", "New Order", "Pet Shop Boys")),
        g("darkwave", "Darkwave", "Darkwave", "eu", 50.1f, 8.6f, 2, 1.06f, "eu_electronic", listOf("post_punk", "turkish_darkwave"), "Cold wave synths paired with gothic melancholy.", "Soğuk wave synth'leri ve gotik melankoli.", "Darkwave Essentials", listOf("Lebanon Hanover", "Boy Harsher", "Clan of Xymox")),
        g("drill", "NY & Global Drill", "NY Drill", "na", 40.6f, -73.6f, 2, 1.24f, "boombap", listOf("uk_drill", "trap"), "Brooklyn sliding 808s and gritty street cadence.", "Brooklyn çıkışlı kayan 808'ler ve sert akış.", "NY Drill Hits", listOf("Pop Smoke", "Fivio Foreign", "Kay Flock")),
        g("drift_phonk", "Drift Phonk", "Drift Phonk", "russia", 56.0f, 44.0f, 2, 1.18f, "ru_post_punk", listOf("phonk"), "High-octane distorted cowbells and street-drift bass.", "Yüksek oktanlı distorsiyonlu cowbell ve drift bası.", "Drift Phonk", listOf("Kordhell", "DVRST", "Ghostface Playa")),
        g("heavy_metal", "Classic Heavy Metal", "Heavy Metal", "uk", 54.5f, -1.6f, 1, 1.32f, "uk_rock", listOf("british_metal", "nordic_metal"), "Crushing distortion, soaring vocals and twin guitars.", "Güçlü distorsiyon, tiz vokaller ve ikili gitar soloları.", "Heavy Metal Classics", listOf("Metallica", "Iron Maiden", "Judas Priest")),
    ).map(::clampInsideLandmass)
