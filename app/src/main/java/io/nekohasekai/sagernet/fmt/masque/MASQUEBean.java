/******************************************************************************
 *                                                                            *
 * Copyright (C) 2026  dyhkwong                                               *
 *                                                                            *
 * This program is free software: you can redistribute it and/or modify       *
 * it under the terms of the GNU General Public License as published by       *
 * the Free Software Foundation, either version 3 of the License, or          *
 *  (at your option) any later version.                                       *
 *                                                                            *
 * This program is distributed in the hope that it will be useful,            *
 * but WITHOUT ANY WARRANTY; without even the implied warranty of             *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the              *
 * GNU General Public License for more details.                               *
 *                                                                            *
 * You should have received a copy of the GNU General Public License          *
 * along with this program. If not, see <https://www.gnu.org/licenses/>.      *
 *                                                                            *
 ******************************************************************************/

package io.nekohasekai.sagernet.fmt.masque;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;
import io.nekohasekai.sagernet.ktx.NetsKt;
import libexclavecore.Libexclavecore;

public class MASQUEBean extends AbstractBean {

    public String username;
    public String password;
    public String uriTemplate;
    public Boolean http3;
    public String security;
    public Integer mtu;
    public String sni;
    public String certificates;
    public String pinnedPeerCertificateChainSha256;
    public String pinnedPeerCertificatePublicKeySha256;
    public String pinnedPeerCertificateSha256;
    public Boolean allowInsecure;
    public String utlsFingerprint;
    public Boolean echEnabled;
    public String echConfigList;
    public String echQueryName;
    public String mtlsCertificate;
    public String mtlsCertificatePrivateKey;
    public String serverNameToVerify;

    @Override
    public void initializeDefaultValues() {
        super.initializeDefaultValues();
        if (username == null) username = "";
        if (password == null) password = "";
        if (uriTemplate == null) uriTemplate = "";
        if (http3 == null) http3 = true;
        if (security == null) security = "tls";
        if (mtu == null) mtu = 0;
        if (sni == null) sni = "";
        if (certificates == null) certificates = "";
        if (pinnedPeerCertificateChainSha256 == null) pinnedPeerCertificateChainSha256 = "";
        if (pinnedPeerCertificatePublicKeySha256 == null) pinnedPeerCertificatePublicKeySha256 = "";
        if (pinnedPeerCertificateSha256 == null) pinnedPeerCertificateSha256 = "";
        if (allowInsecure == null) allowInsecure = false;
        if (utlsFingerprint == null) utlsFingerprint = "";
        if (echEnabled == null) echEnabled = false;
        if (echConfigList == null) echConfigList = "";
        if (echQueryName == null) echQueryName = "";
        if (mtlsCertificate == null) mtlsCertificate = "";
        if (mtlsCertificatePrivateKey == null) mtlsCertificatePrivateKey = "";
        if (serverNameToVerify == null) serverNameToVerify = "";
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(3);
        super.serialize(output);
        output.writeString(username);
        output.writeString(password);
        output.writeString(uriTemplate);
        output.writeBoolean(http3);
        output.writeString(security);
        output.writeInt(mtu);
        output.writeString(sni);
        output.writeString(certificates);
        output.writeString(pinnedPeerCertificateChainSha256);
        output.writeString(pinnedPeerCertificatePublicKeySha256);
        output.writeString(pinnedPeerCertificateSha256);
        output.writeBoolean(allowInsecure);
        output.writeString(utlsFingerprint);
        output.writeString(echConfigList);
        output.writeString(mtlsCertificate);
        output.writeString(mtlsCertificatePrivateKey);
        output.writeBoolean(echEnabled);
        output.writeString(serverNameToVerify);
        output.writeString(echQueryName);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        username = input.readString();
        password = input.readString();
        uriTemplate = input.readString();
        if (version == 1) {
            http3 = input.readInt() == 3;
        } else /*if (version == 0 || version >= 2)*/ {
            http3 = input.readBoolean();
        }
        if (version >= 1) {
            security = input.readString();
        } else {
            security = "tls";
        }
        mtu = input.readInt();
        sni = input.readString();
        certificates = input.readString();
        pinnedPeerCertificateChainSha256 = input.readString();
        pinnedPeerCertificatePublicKeySha256 = input.readString();
        pinnedPeerCertificateSha256 = input.readString();
        allowInsecure = input.readBoolean();
        if (version <= 2) {
            utlsFingerprint = input.readString().replace("hello", "");
        } else {
            utlsFingerprint = input.readString();
        }
        echConfigList = input.readString();
        mtlsCertificate = input.readString();
        mtlsCertificatePrivateKey = input.readString();
        echEnabled = input.readBoolean();
        serverNameToVerify = input.readString();
        echQueryName = input.readString();
    }

    @Override
    public void applyFeatureSettings(AbstractBean other) {
        if (!(other instanceof MASQUEBean bean)) return;
        bean.mtu = mtu;
        if (allowInsecure) {
            bean.allowInsecure = true;
        }
        if (bean.certificates == null || bean.certificates.isEmpty() && !certificates.isEmpty()) {
            bean.certificates = certificates;
        }
        if (bean.pinnedPeerCertificateChainSha256 == null || bean.pinnedPeerCertificateChainSha256.isEmpty() &&
                !pinnedPeerCertificateChainSha256.isEmpty()) {
            bean.pinnedPeerCertificateChainSha256 = pinnedPeerCertificateChainSha256;
        }
        if (bean.pinnedPeerCertificatePublicKeySha256 == null || bean.pinnedPeerCertificatePublicKeySha256.isEmpty() &&
                !pinnedPeerCertificatePublicKeySha256.isEmpty()) {
            bean.pinnedPeerCertificatePublicKeySha256 = pinnedPeerCertificatePublicKeySha256;
        }
        if (bean.pinnedPeerCertificateSha256 == null || bean.pinnedPeerCertificateSha256.isEmpty() &&
                !pinnedPeerCertificateSha256.isEmpty()) {
            bean.pinnedPeerCertificateSha256 = pinnedPeerCertificateSha256;
        }
        bean.utlsFingerprint = utlsFingerprint;
        bean.echEnabled = echEnabled;
        bean.echConfigList = echConfigList;
        bean.echQueryName = echQueryName;
    }

    @NotNull
    @Override
    public MASQUEBean clone() {
        return KryoConverters.deserialize(new MASQUEBean(), KryoConverters.serialize(this));
    }

    public static final Creator<MASQUEBean> CREATOR = new CREATOR<>() {
        @NonNull
        @Override
        public MASQUEBean newInstance() {
            return new MASQUEBean();
        }

        @Override
        public MASQUEBean[] newArray(int size) {
            return new MASQUEBean[size];
        }
    };

    @Override
    public boolean isInsecure() {
        if (Libexclavecore.isLoopbackIP(serverAddress) || serverAddress.equals("localhost")) {
            return false;
        }
        if (echEnabled) {
            // do not care if DNS server is reliable or not
            return false;
        }
        if (!allowInsecure) {
            return false;
        }
        if (!pinnedPeerCertificateChainSha256.isEmpty()) {
            return false;
        }
        if (!pinnedPeerCertificatePublicKeySha256.isEmpty()) {
            return false;
        }
        if (!pinnedPeerCertificateSha256.isEmpty()) {
            return false;
        }
        if (!NetsKt.listByLineOrComma(serverNameToVerify).isEmpty()) {
            return false;
        }
        return true;
    }

}
