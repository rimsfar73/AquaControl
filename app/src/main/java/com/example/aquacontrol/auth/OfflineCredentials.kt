package com.example.aquacontrol.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.aquacontrol.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Verificador no reversible, ligado al dispositivo y al servidor. Nunca persiste el JWT. */
class OfflineCredentials(context: Context) {
    private val prefs = context.getSharedPreferences("offline_credentials_v51", Context.MODE_PRIVATE)
    private val server = BuildConfig.BACKEND_URL.trim().trimEnd('/')
    private fun id(user: String) = scope(server, user)
    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return (ks.getKey("aqua_offline_v51", null) as? SecretKey) ?: KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore"
        ).apply {
            init(KeyGenParameterSpec.Builder("aqua_offline_v51", KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY)
                .setDigests(KeyProperties.DIGEST_SHA256).build())
        }.generateKey()
    }
    private fun digest(user: String, password: String, salt: ByteArray, rol: String, issued: Long, expires: Long): ByteArray {
        // SHA-256 PBKDF2 está disponible desde API 26. En 24/25 no se habilita offline.
        check(android.os.Build.VERSION.SDK_INT >= 26) { "Offline requiere Android 8 o posterior." }
        val spec = PBEKeySpec(password.toCharArray(), salt, 600_000, 256)
        val derived = try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
        return try { Mac.getInstance("HmacSHA256").apply { init(key()); update("${id(user)}|$rol|$issued|$expires".toByteArray(Charsets.UTF_8)) }.doFinal(derived) }
        finally { derived.fill(0) }
    }
    suspend fun habilitar(user: String, password: String, rol: String): AuthSessionManager.Cuenta = withContext(Dispatchers.IO) {
        require(rol in setOf("ROLE_OPERARIO", "ROLE_SUPERVISOR"))
        val now = System.currentTimeMillis(); val k = id(user); val expires = now + 24 * 60 * 60 * 1000L
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val salt = ByteArray(32).also { SecureRandom().nextBytes(it) }
            check(prefs.edit().putString("$k.salt", enc(salt)).putString("$k.hash", enc(digest(user,password,salt,rol,now,expires)))
                .putString("$k.role", rol).putLong("$k.issued", now).putLong("$k.exp", expires)
                .putInt("$k.fail", 0).commit())
        }
        AuthSessionManager.Cuenta(user, rol, k, expires)
    }
    suspend fun verificar(user: String, password: String): AuthSessionManager.Cuenta? = withContext(Dispatchers.IO) {
        val k = id(user); val now = System.currentTimeMillis(); val exp = prefs.getLong("$k.exp",0)
        val rol = prefs.getString("$k.role",null) ?: return@withContext null
        if (rol !in setOf("ROLE_OPERARIO","ROLE_SUPERVISOR") || now < prefs.getLong("$k.issued",0) || now >= exp || prefs.getInt("$k.fail",0) >= 5) return@withContext null
        val salt = prefs.getString("$k.salt",null) ?: return@withContext null
        val hash = prefs.getString("$k.hash",null) ?: return@withContext null
        // Contabilizar antes de verificar; después de cinco fallos se exige login remoto.
        check(prefs.edit().putInt("$k.fail",prefs.getInt("$k.fail",0)+1).commit())
        if (!MessageDigest.isEqual(dec(hash),digest(user,password,dec(salt),rol,prefs.getLong("$k.issued",0),exp))) return@withContext null
        check(prefs.edit().putInt("$k.fail",0).commit())
        AuthSessionManager.Cuenta(user,rol,k,exp)
    }
    fun revocar(user: String) { prefs.edit().remove("${id(user)}.hash").remove("${id(user)}.role").commit() }
    private fun enc(a: ByteArray) = Base64.encodeToString(a,Base64.NO_WRAP)
    private fun dec(a: String) = Base64.decode(a,Base64.NO_WRAP)
    companion object {
        fun scope(server: String, user: String): String = MessageDigest.getInstance("SHA-256")
            .digest((server.trimEnd('/') + "\u0000" + user).toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}
