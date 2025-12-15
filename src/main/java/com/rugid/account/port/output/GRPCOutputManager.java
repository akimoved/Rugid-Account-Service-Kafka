package com.rugid.account.port.output;

import java.net.URL;

public interface GRPCOutputManager {
    void sendDeletePictureMessage(URL url);
}
