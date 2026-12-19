                // IPVIO, MPL-2.0. Insert into openvpn/mbedtls/ssl/sslctx.hpp
                // immediately before "// client cert+key" in SSL's constructor.
                // OpenVPN providers often use one CA across a pool of gateways.
                // When Core uses its own certificate identity checks, explicitly
                // select them for Mbed TLS 3.6. Keep VERIFY_REQUIRED and the CA chain.
                else if (!hostname && c.ca_chain && !(c.flags & SSLConst::NO_VERIFY_PEER)
                         && (c.eku == "TLS Web Server Authentication"
                             || c.verify_x509_name.get_mode() != VerifyX509Name::VERIFY_X509_NONE))
                {
                    if (mbedtls_ssl_set_hostname(ssl, nullptr))
                        throw MbedTLSException("OpenVPN certificate verification setup failed");
                }
