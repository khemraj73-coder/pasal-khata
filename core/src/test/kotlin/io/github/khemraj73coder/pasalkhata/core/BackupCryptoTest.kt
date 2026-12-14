// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
package io.github.khemraj73coder.pasalkhata.core
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFails
class BackupCryptoTest{
 @Test fun roundTrip(){val b="नमस्ते".toByteArray();val p="long-test-passphrase".toCharArray();assertContentEquals(b,BackupCrypto.decrypt(BackupCrypto.encrypt(b,p),p))}
 @Test fun tamperingFails(){val p="long-test-passphrase".toCharArray();val b=BackupCrypto.encrypt(byteArrayOf(1,2),p);b[b.lastIndex]=(b.last().toInt() xor 1).toByte();assertFails{BackupCrypto.decrypt(b,p)}}
}
