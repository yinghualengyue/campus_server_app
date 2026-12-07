package com.xiaoban.campus.data

import org.junit.Assert.*
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class LocalConnectionProofTest {
    @Test fun verifiesComputerProofAndRejectsTamperingOrOtherComputer() {
        val generator=KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }
        val keys=generator.generateKeyPair()
        val bytes="{\"service\":\"campus-local-v1\",\"nonce\":\"test\",\"port\":8082}".toByteArray()
        val signature=Signature.getInstance("SHA256withECDSA").run {initSign(keys.private);update(bytes);sign()}
        val encoder=Base64.getEncoder()
        val publicKey=encoder.encodeToString(keys.public.encoded)
        assertArrayEquals(bytes,LocalConnectionProof.verifiedBytes(publicKey,encoder.encodeToString(bytes),encoder.encodeToString(signature)))
        assertNull(LocalConnectionProof.verifiedBytes(publicKey,encoder.encodeToString(bytes+1),encoder.encodeToString(signature)))
        assertNull(LocalConnectionProof.verifiedBytes(encoder.encodeToString(generator.generateKeyPair().public.encoded),encoder.encodeToString(bytes),encoder.encodeToString(signature)))
        assertNull(LocalConnectionProof.verifiedBytes(publicKey,"invalid",encoder.encodeToString(signature)))
        assertNull(LocalConnectionProof.verifiedBytes(publicKey,"A".repeat(4096),encoder.encodeToString(signature)))
    }
    @Test fun acceptsOnlyLocalDefaultsForAutomaticMigration() {
        for(url in listOf("http://127.0.0.1:8080","http://10.0.2.2:8080","http://192.168.52.163:8082","http://172.31.0.4:8082"))assertTrue(url,LocalConnectionProof.localEndpoint(url))
        for(url in listOf("https://example.com","http://8.8.8.8:8082","http://172.32.0.1","http://user@10.0.0.1","http://192.168.2.1?x=y","http://192.168.2.1#part"))assertFalse(url,LocalConnectionProof.localEndpoint(url))
    }
    @Test fun computesBroadcastAndFiltersUnrelatedSubnets() {
        assertEquals("192.168.52.255",LocalConnectionProof.broadcast("192.168.52.163",24))
        assertEquals("10.17.255.255",LocalConnectionProof.broadcast("10.17.37.163",16))
        assertTrue(LocalConnectionProof.sameSubnet("192.168.52.163","192.168.52.234",24))
        assertFalse(LocalConnectionProof.sameSubnet("192.168.51.163","192.168.52.234",24))
        assertNull(LocalConnectionProof.broadcast("256.2.3.4",24))
        assertNull(LocalConnectionProof.broadcast("10.2.3.4",0))
        assertFalse(LocalConnectionProof.privateAddress("10.2.3.4.evil"))
    }
    @Test fun mediaFollowsVerifiedConnectionAcrossAlternateBackendPorts() {
        assertEquals("http://192.168.52.163:8082/profile/upload/a.jpg",campusMediaSource("http://127.0.0.1:8083/profile/upload/a.jpg","http://192.168.52.163:8082"))
    }
}
