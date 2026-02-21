/**
 * Copyright (C) 2022 Bonitasoft S.A.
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
package org.kireibpm.console.common.server.servlet;

import java.util.Optional;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;
import org.kireibpm.engine.api.APIClient;
import org.kireibpm.engine.api.ApplicationAPI;
import org.kireibpm.engine.business.application.Application;
import org.kireibpm.engine.business.application.ApplicationNotFoundException;
import org.kireibpm.engine.business.application.ApplicationUpdater;
import org.kireibpm.engine.business.application.Icon;
import org.kireibpm.engine.exception.AlreadyExistsException;
import org.kireibpm.engine.exception.NotFoundException;
import org.kireibpm.engine.exception.UpdateException;
import org.kireibpm.engine.session.APISession;
import org.kireibpm.web.toolkit.client.common.exception.api.APIException;
import org.kireibpm.web.toolkit.client.common.exception.api.APIItemNotFoundException;
import org.kireibpm.web.toolkit.client.common.exception.http.ServerException;
import org.kireibpm.web.toolkit.client.data.APIID;

@Slf4j
public class ApplicationIconServlet extends IconServlet {

    @Override
    protected Optional<IconContent> retrieveIcon(Long iconId, APISession apiSession) {
        ApplicationAPI applicationApi = getApplicationApi(apiSession);
        try {
            Icon icon = applicationApi.getIconOfApplication(iconId);
            if (icon != null) {
                return Optional.of(new IconContent(icon.getContent(), icon.getMimeType()));
            } else {
                return Optional.empty();
            }
        } catch (NotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     *
     * @deprecated as of 9.0.0, Application icon should be deleted/updated at startup.
     */
    @Override
    @Deprecated(since = "9.0.0")
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException {
        log.warn("DELETE request on Application Icon is deprecated! " +
                "An application icon should be deleted or updated at startup instead.");
        super.doDelete(request, response);
    }

    /**
     * {@inheritDoc}
     *
     * @deprecated as of 9.0.0, Application icon should be deleted/updated at startup.
     */
    @Override
    @Deprecated(since = "9.0.0")
    protected void deleteIcon(Long entityId, APISession apiSession, HttpServletRequest request) throws ServerException {
        ApplicationAPI applicationApi = getApplicationApi(apiSession);
        ApplicationUpdater updater = new ApplicationUpdater();
        updater.setIcon(null, null);
        try {
            applicationApi.updateApplication(entityId, updater);
        } catch (ApplicationNotFoundException e) {
            throw new APIItemNotFoundException(Application.class.getName(), APIID.makeAPIID(entityId));
        } catch (UpdateException | AlreadyExistsException e) {
            throw new APIException(e);
        }
    }

    ApplicationAPI getApplicationApi(APISession apiSession) {
        return new APIClient(apiSession).getApplicationAPI();
    }

}
