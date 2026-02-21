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
package org.kireibpm.engine.execution.state;

import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.core.process.definition.model.SProcessDefinition;
import org.kireibpm.engine.core.process.instance.api.exceptions.SActivityStateExecutionException;
import org.kireibpm.engine.core.process.instance.api.states.StateCode;
import org.kireibpm.engine.core.process.instance.model.SFlowNodeInstance;
import org.kireibpm.engine.core.process.instance.model.SReceiveTaskInstance;
import org.kireibpm.engine.execution.StateBehaviors;
import org.kireibpm.engine.execution.WaitingEventsInterrupter;
import org.springframework.stereotype.Component;

@Component
public class AbortingReceiveTaskState extends AbortingFlowNodeContainerState {

    private final WaitingEventsInterrupter waitingEventsInterrupter;

    public AbortingReceiveTaskState(final StateBehaviors stateBehaviors,
            WaitingEventsInterrupter waitingEventsInterrupter) {
        super(stateBehaviors);
        this.waitingEventsInterrupter = waitingEventsInterrupter;
    }

    @Override
    public int getId() {
        return 38;
    }

    @Override
    public StateCode execute(final SProcessDefinition processDefinition, final SFlowNodeInstance instance)
            throws SActivityStateExecutionException {
        try {
            final SReceiveTaskInstance receiveTaskInstance = (SReceiveTaskInstance) instance;
            waitingEventsInterrupter.interruptWaitingEvents(receiveTaskInstance);
        } catch (final SBonitaException e) {
            throw new SActivityStateExecutionException(e);
        }
        return super.execute(processDefinition, instance);
    }

}
