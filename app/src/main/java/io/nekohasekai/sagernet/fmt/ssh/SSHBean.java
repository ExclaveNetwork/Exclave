/******************************************************************************
 * Copyright (C) 2021 by nekohasekai <contact-git@sekai.icu>                  *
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
 * along with this program. If not, see <http://www.gnu.org/licenses/>.       *
 *                                                                            *
 ******************************************************************************/

package io.nekohasekai.sagernet.fmt.ssh;

import androidx.annotation.NonNull;

import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;

import org.jetbrains.annotations.NotNull;

import io.nekohasekai.sagernet.fmt.AbstractBean;
import io.nekohasekai.sagernet.fmt.KryoConverters;
import io.nekohasekai.sagernet.ktx.NetsKt;
import libexclavecore.Libexclavecore;

public class SSHBean extends AbstractBean {

    public String username;
    public String password;
    public String privateKey;
    public String privateKeyPassphrase;
    public String hostKey;
    public Boolean skipHostKeyVerification;
    public Integer keepaliveInterval;

    @Override
    public void initializeDefaultValues() {
        if (serverPort == null) serverPort = 22;
        super.initializeDefaultValues();
        if (username == null) username = "root";
        if (password == null) password = "";
        if (privateKey == null) privateKey = "";
        if (privateKeyPassphrase == null) privateKeyPassphrase = "";
        if (hostKey == null) hostKey = "";
        if (skipHostKeyVerification == null) skipHostKeyVerification = false;
        if (keepaliveInterval == null) keepaliveInterval = 0;
    }

    @Override
    public void serialize(ByteBufferOutput output) {
        output.writeInt(2);
        super.serialize(output);
        output.writeString(username);
        output.writeString(password);
        output.writeString(privateKey);
        output.writeString(privateKeyPassphrase);
        output.writeString(hostKey);
        if (!hostKey.isEmpty()) {
            output.writeBoolean(false);
        } else {
            output.writeBoolean(skipHostKeyVerification);
        }
        output.writeInt(keepaliveInterval);
    }

    @Override
    public void deserialize(ByteBufferInput input) {
        int version = input.readInt();
        super.deserialize(input);
        username = input.readString();
        if (version <= 1) {
            int authType = input.readInt();
            switch (authType) {
                case 0: // AUTH_TYPE_NONE
                    break;
                case 1: // AUTH_TYPE_PASSWORD
                    password = input.readString();
                    break;
                case 2: // AUTH_TYPE_PUBLIC_KEY
                    privateKey = input.readString();
                    privateKeyPassphrase = input.readString();
                    break;
            }
        } else {
            password = input.readString();
            privateKey = input.readString();
            privateKeyPassphrase = input.readString();
        }
        hostKey = input.readString();
        if (version <= 1) {
            if (hostKey.isEmpty()) {
                skipHostKeyVerification = true;
            }
        } else {
            if (!hostKey.isEmpty()) {
                input.readBoolean();
                skipHostKeyVerification = false;
            } else {
                skipHostKeyVerification = input.readBoolean();
            }
        }
        if (version >= 1) {
            keepaliveInterval = input.readInt();
        }
    }


    @Override
    public void applyFeatureSettings(AbstractBean other) {
        if (!(other instanceof SSHBean bean)) return;
        if (bean.hostKey == null || bean.hostKey.isEmpty() && !hostKey.isEmpty()) {
            bean.hostKey = hostKey;
            if (!hostKey.isEmpty()) {
                bean.skipHostKeyVerification = false;
            }
        }
        bean.keepaliveInterval = keepaliveInterval;
    }


    @NotNull
    @Override
    public SSHBean clone() {
        return KryoConverters.deserialize(new SSHBean(), KryoConverters.serialize(this));
    }

    public static final Creator<SSHBean> CREATOR = new CREATOR<SSHBean>() {
        @NonNull
        @Override
        public SSHBean newInstance() {
            return new SSHBean();
        }

        @Override
        public SSHBean[] newArray(int size) {
            return new SSHBean[size];
        }
    };

    @Override
    public boolean isInsecure() {
        if (Libexclavecore.isLoopbackIP(serverAddress) || serverAddress.equals("localhost")) {
            return false;
        }
        if (!skipHostKeyVerification) {
            return false;
        }
        return true;
    }

}
