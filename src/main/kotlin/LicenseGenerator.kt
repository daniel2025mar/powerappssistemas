import com.example.powerappssistemas.License
import com.example.powerappssistemas.LicenseType

fun generateProLicenses(count: Int = 100): List<License> {
    val licenses = mutableListOf<License>()
    for (i in 1..count) {
        val num6 = (100000..999999).random()
        val num2 = (10..99).random()
        val key = "PA${num6}A.${num2}X"
        val email = "user$i@pro.com"
        val license = License(email, key, LicenseType.PRO)
        licenses.add(license)
    }
    return licenses
}
