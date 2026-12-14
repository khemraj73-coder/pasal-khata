// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
object BackupCrypto{
 private const val ITERATIONS=210000
 fun encrypt(data:ByteArray,pass:CharArray):ByteArray{require(pass.size>=10);val rnd=SecureRandom();val salt=ByteArray(16).also(rnd::nextBytes);val nonce=ByteArray(12).also(rnd::nextBytes);val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key(pass,salt),GCMParameterSpec(128,nonce));return byteArrayOf(1)+salt+nonce+c.doFinal(data)}
 fun decrypt(blob:ByteArray,pass:CharArray):ByteArray{require(blob.size>=45&&blob[0].toInt()==1);val c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(pass,blob.copyOfRange(1,17)),GCMParameterSpec(128,blob.copyOfRange(17,29)));return c.doFinal(blob.copyOfRange(29,blob.size))}
 private fun key(pass:CharArray,salt:ByteArray):SecretKeySpec{val spec=PBEKeySpec(pass,salt,ITERATIONS,256);return try{SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded,"AES")}finally{spec.clearPassword()}}
}
