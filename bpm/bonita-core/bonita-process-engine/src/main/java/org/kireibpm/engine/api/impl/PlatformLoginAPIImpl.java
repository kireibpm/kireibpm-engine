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
package org.kireibpm.engine.api.impl;

import java.util.Date;

import org.kireibpm.engine.api.PlatformLoginAPI;
import org.kireibpm.engine.api.impl.transaction.CustomTransactions;
import org.kireibpm.engine.core.platform.login.PlatformLoginService;
import org.kireibpm.engine.core.platform.login.SInvalidPlatformCredentialsException;
import org.kireibpm.engine.core.platform.login.SPlatformLoginException;
import org.kireibpm.engine.platform.InvalidPlatformCredentialsException;
import org.kireibpm.engine.platform.PlatformLoginException;
import org.kireibpm.engine.platform.PlatformLogoutException;
import org.kireibpm.engine.platform.session.SSessionNotFoundException;
import org.kireibpm.engine.platform.session.model.SPlatformSession;
import org.kireibpm.engine.service.ServiceAccessor;
import org.kireibpm.engine.service.impl.ServiceAccessorFactory;
import org.kireibpm.engine.session.PlatformSession;
import org.kireibpm.engine.session.SessionNotFoundException;
import org.kireibpm.engine.session.impl.PlatformSessionImpl;

/**
 * @author Matthieu Chaffotte
 * @author Elias Ricken de Medeiros
 */
public class PlatformLoginAPIImpl implements PlatformLoginAPI {

    @Override
    @CustomTransactions
    @AvailableOnStoppedNode
    public PlatformSession login(final String userName, final String password) throws PlatformLoginException {
        ServiceAccessor serviceAccessor;
        try {
            serviceAccessor = ServiceAccessorFactory.getInstance().createServiceAccessor();
        } catch (final Exception e) {
            throw new PlatformLoginException(e);
        }
        final PlatformLoginService platformLoginService = serviceAccessor.getPlatformLoginService();

        final SPlatformSession platformSession;
        try {
            platformSession = platformLoginService.login(userName, password);
        } catch (SPlatformLoginException e) {
            throw new PlatformLoginException(e);
        } catch (SInvalidPlatformCredentialsException ignored) {
            throw new InvalidPlatformCredentialsException("Wrong username of password");
        }
        final long id = platformSession.getId();
        final Date creationDate = platformSession.getCreationDate();
        final long duration = platformSession.getDuration();
        final long userId = platformSession.getUserId();
        return new PlatformSessionImpl(id, creationDate, duration, userName, userId);
    }

    @Override
    @CustomTransactions
    @AvailableOnStoppedNode
    public void logout(final PlatformSession session) throws PlatformLogoutException, SessionNotFoundException {
        ServiceAccessor serviceAccessor;
        try {
            serviceAccessor = ServiceAccessorFactory.getInstance().createServiceAccessor();
        } catch (final Exception e) {
            throw new PlatformLogoutException(e);
        }
        final PlatformLoginService platformLoginService = serviceAccessor.getPlatformLoginService();
        try {
            platformLoginService.logout(session.getId());
        } catch (final SSessionNotFoundException e) {
            throw new SessionNotFoundException(e);
        }
    }

}
