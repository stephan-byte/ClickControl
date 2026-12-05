package com.jorns.clickcontrol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LinkPolicyTest {
    @Test fun acceptsHttps() = assertEquals("https://example.com/video?id=1", LinkPolicy.normalizeHttpUrl("https://example.com/video?id=1"))
    @Test fun acceptsHttp() = assertEquals("http://example.com/", LinkPolicy.normalizeHttpUrl("http://example.com/"))
    @Test fun trimsWhitespace() = assertEquals("https://example.com/", LinkPolicy.normalizeHttpUrl("  https://example.com/  "))
    @Test fun normalizesSchemeCase() = assertEquals("https://example.com/", LinkPolicy.normalizeHttpUrl("HTTPS://example.com/"))
    @Test fun rejectsJavascriptScheme() = assertNull(LinkPolicy.normalizeHttpUrl("javascript:alert(1)"))
    @Test fun rejectsFileScheme() = assertNull(LinkPolicy.normalizeHttpUrl("file:///etc/passwd"))
    @Test fun rejectsFtpScheme() = assertNull(LinkPolicy.normalizeHttpUrl("ftp://example.com/file"))
    @Test fun rejectsMissingHost() = assertNull(LinkPolicy.normalizeHttpUrl("https:///missing-host"))
    @Test fun rejectsEmbeddedCredentials() = assertNull(LinkPolicy.normalizeHttpUrl("https://user:password@example.com/"))
    @Test fun rejectsBlankInput() = assertNull(LinkPolicy.normalizeHttpUrl("   "))
    @Test fun rejectsMalformedPort() = assertNull(LinkPolicy.normalizeHttpUrl("https://example.com:bad/"))
    @Test fun rejectsControlCharacters() = assertNull(LinkPolicy.normalizeHttpUrl("https://example.com/\nheader"))
    @Test fun rejectsBackslashAuthorityConfusion() = assertNull(LinkPolicy.normalizeHttpUrl("https://example.com\\@evil.example/"))
    @Test fun rejectsRelativeUrl() = assertNull(LinkPolicy.normalizeHttpUrl("//example.com/path"))
    @Test fun rejectsPortOutOfRange() = assertNull(LinkPolicy.normalizeHttpUrl("https://example.com:65536/"))
    @Test fun acceptsIpv4AndExplicitPort() = assertEquals("https://127.0.0.1:8443/health", LinkPolicy.normalizeHttpUrl("https://127.0.0.1:8443/health"))
}
