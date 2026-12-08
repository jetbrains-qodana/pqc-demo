package org.pqc.demo.falsePositives;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;

/**
 * False positive: the name passed to {@code SSLContext.getInstance} only selects the protocols that are
 * enabled by default. This engine is restricted to TLS 1.3 afterwards.
 */
public class RestrictedTlsContext {

    static SSLEngine tls13OnlyEngine() throws Exception {
        SSLContext context = SSLContext.getInstance("TLSv1.2"); // FP: TLS 1.2
        context.init(null, null, null);
        SSLEngine engine = context.createSSLEngine();
        engine.setEnabledProtocols(new String[]{"TLSv1.3"});
        return engine;
    }
}
