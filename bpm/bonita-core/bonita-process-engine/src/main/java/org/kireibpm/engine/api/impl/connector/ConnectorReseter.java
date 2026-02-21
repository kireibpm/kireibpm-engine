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
package org.kireibpm.engine.api.impl.connector;

import org.kireibpm.engine.bpm.connector.ConnectorStateReset;
import org.kireibpm.engine.bpm.flownode.ActivityExecutionException;
import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.core.connector.ConnectorInstanceService;
import org.kireibpm.engine.core.process.instance.model.SConnectorInstanceWithFailureInfo;

/**
 * @author Elias Ricken de Medeiros
 */
public class ConnectorReseter {

    private ConnectorInstanceService connectorInstanceService;

    public ConnectorReseter(final ConnectorInstanceService connectorInstanceService) {
        this.connectorInstanceService = connectorInstanceService;
    }

    /**
     * Reset the {@link org.kireibpm.engine.core.process.instance.model.SConnectorInstanceWithFailureInfo} to the
     * given state
     *
     * @param connectorInstanceWithFailure {@code SConnectorInstance} identifier
     * @param state the new {@code SConnectorInstance} state
     * @throws ActivityExecutionException
     */
    public void resetState(SConnectorInstanceWithFailureInfo connectorInstanceWithFailure, ConnectorStateReset state)
            throws ActivityExecutionException {
        try {
            // set state
            connectorInstanceService.setState(connectorInstanceWithFailure, state.name());
            // clean stack trace if necessary
            if (connectorInstanceWithFailure.getStackTrace() != null) {
                connectorInstanceService.setConnectorInstanceFailureException(connectorInstanceWithFailure, null);
            }
        } catch (SBonitaException e) {
            throw new ActivityExecutionException(e);
        }

    }

}
