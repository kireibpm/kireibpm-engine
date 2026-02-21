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
package org.kireibpm.engine.login;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.kireibpm.engine.CommonAPIIT;
import org.kireibpm.engine.api.PlatformAPIAccessor;
import org.kireibpm.engine.api.PlatformCommandAPI;
import org.kireibpm.engine.api.PlatformLoginAPI;
import org.kireibpm.engine.exception.BonitaException;
import org.kireibpm.engine.session.PlatformSession;
import org.kireibpm.engine.session.SessionNotFoundException;
import org.junit.Before;
import org.junit.Test;

/**
 * @author Elias Ricken de Medeiros
 */
public class PlatformLoginAPIIT extends CommonAPIIT {

    private static final String COMMAND_NAME = "deletePlatformSessionCommand";

    private static PlatformLoginAPI platformLoginAPI;

    @Before
    public void before() throws BonitaException, IOException {
        platformLoginAPI = PlatformAPIAccessor.getPlatformLoginAPI();
    }

    @Test(expected = SessionNotFoundException.class)
    public void testSessionNotFoundExceptionIsThrownAfterSessionDeletion() throws Exception {
        // login to create a session
        final PlatformSession sessionToDelete = platformLoginAPI.login("platformAdmin", "platform");

        // delete the session created by the login
        deleteSession(sessionToDelete.getId());

        // will throw SessionNotFoundException
        platformLoginAPI.logout(sessionToDelete);
    }

    private void deleteSession(final long sessionId) throws Exception {
        // create a new session to deploy and execute commands
        final PlatformSession session = platformLoginAPI.login("platformAdmin", "platform");
        final PlatformCommandAPI platformCommandAPI = PlatformAPIAccessor.getPlatformCommandAPI(session);

        // register and execute a command to delete a session
        platformCommandAPI.register(COMMAND_NAME, "Deletes a platform session based on its sessionId",
                "org.kireibpm.engine.command.DeletePlatformSessionCommand");
        final Map<String, Serializable> parameters = new HashMap<String, Serializable>();
        parameters.put("sessionId", sessionId);
        platformCommandAPI.execute(COMMAND_NAME, parameters);
        platformCommandAPI.unregister(COMMAND_NAME);

        // logout
        platformLoginAPI.logout(session);
    }
}
