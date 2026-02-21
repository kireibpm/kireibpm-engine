/**
 * Copyright (C) 2019 Bonitasoft S.A.
 * Bonitasoft, 32 rue Gustave Eiffel - 38000 Grenoble
 * This library is free software; you can redistribute it and/or modify it under the terms
 * of the GNU Lesser General Public License as published by the Free Software Foundation
 * version 2.1 of the License.
 * This library is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 * You should have received a copy of the GNU Lesser General Public License along with this
 * program; if not, write to the Free Software Foundation, Inc., 51 Franklin Street, Fifth
 * Floor, Boston, MA 02110-1301, USA.
 **/
package org.kireibpm.engine.test;

import org.kireibpm.engine.api.APIClient;
import org.kireibpm.engine.api.LoginAPI;
import org.kireibpm.engine.api.PlatformAPI;
import org.kireibpm.engine.api.PlatformAPIAccessor;
import org.kireibpm.engine.api.PlatformLoginAPI;
import org.kireibpm.engine.api.TenantAPIAccessor;
import org.kireibpm.engine.exception.BonitaException;
import org.kireibpm.engine.exception.BonitaHomeNotSetException;
import org.kireibpm.engine.exception.ServerAPIException;
import org.kireibpm.engine.exception.UnknownAPITypeException;
import org.kireibpm.engine.session.PlatformSession;

/**
 * @author Celine Souchet
 */
public class PlatformTestUtil {

    public static final String DEFAULT_TECHNICAL_LOGGER_USERNAME = "install";

    public static final String DEFAULT_TECHNICAL_LOGGER_PASSWORD = "install";

    public PlatformSession loginOnPlatform() throws BonitaException {
        final PlatformLoginAPI platformLoginAPI = getPlatformLoginAPI();
        return platformLoginAPI.login("platformAdmin", "platform");
    }

    public void logoutOnPlatform(final PlatformSession session) throws BonitaException {
        final PlatformLoginAPI platformLoginAPI = getPlatformLoginAPI();
        platformLoginAPI.logout(session);
    }

    public PlatformLoginAPI getPlatformLoginAPI() throws BonitaException {
        return PlatformAPIAccessor.getPlatformLoginAPI();
    }

    public LoginAPI getLoginAPI() throws BonitaHomeNotSetException, ServerAPIException, UnknownAPITypeException {
        return TenantAPIAccessor.getLoginAPI();
    }

    public PlatformAPI getPlatformAPI(final PlatformSession session)
            throws BonitaHomeNotSetException, ServerAPIException, UnknownAPITypeException {
        return PlatformAPIAccessor.getPlatformAPI(session);
    }

    protected void stopAndStartPlatform() throws BonitaException {
        final PlatformSession loginPlatform = loginOnPlatform();
        final PlatformAPI platformAPI = PlatformAPIAccessor.getPlatformAPI(loginPlatform);
        platformAPI.stopNode();
        platformAPI.startNode();
        logoutOnPlatform(loginPlatform);
    }

    public void deployCommandsOnDefaultTenant() throws BonitaException {
        APIClient apiClient = new APIClient();
        apiClient.login(DEFAULT_TECHNICAL_LOGGER_USERNAME, DEFAULT_TECHNICAL_LOGGER_PASSWORD);
        ClientEventUtil.deployCommand(apiClient.getSession());
        apiClient.logout();
    }

}
