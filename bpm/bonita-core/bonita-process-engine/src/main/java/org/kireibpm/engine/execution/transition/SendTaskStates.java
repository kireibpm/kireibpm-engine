/**
 * Copyright (C) 2020 Bonitasoft S.A.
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
package org.kireibpm.engine.execution.transition;

import org.kireibpm.engine.core.process.definition.model.SFlowNodeType;
import org.kireibpm.engine.execution.state.AbortedFlowNodeState;
import org.kireibpm.engine.execution.state.AbortingActivityWithBoundaryState;
import org.kireibpm.engine.execution.state.AbortingBoundaryEventsOnCompletingActivityState;
import org.kireibpm.engine.execution.state.AbortingReceiveTaskState;
import org.kireibpm.engine.execution.state.CancelledFlowNodeState;
import org.kireibpm.engine.execution.state.CancellingActivityWithBoundaryState;
import org.kireibpm.engine.execution.state.CancellingReceiveTaskState;
import org.kireibpm.engine.execution.state.CompletedActivityState;
import org.kireibpm.engine.execution.state.ExecutingAutomaticActivityState;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class SendTaskStates extends FlowNodeStateSequences {

    public SFlowNodeType getFlowNodeType() {
        return SFlowNodeType.SEND_TASK;
    }

    public SendTaskStates(
            AbortingBoundaryEventsOnCompletingActivityState abortingBoundaryEventsOnCompletingActivityState,
            CompletedActivityState completed,
            AbortingActivityWithBoundaryState abortingActivityWithBoundary,
            AbortedFlowNodeState aborted,
            @Qualifier("cancellingActivityWithBoundaryState") CancellingActivityWithBoundaryState cancellingActivityWithBoundary,
            CancelledFlowNodeState cancelled,
            ExecutingAutomaticActivityState executingAutomaticActivity,
            @Qualifier("cancellingReceiveTaskState") CancellingReceiveTaskState cancellingReceiveTask,
            AbortingReceiveTaskState abortingReceiveTask) {

        defineNormalSequence(executingAutomaticActivity, abortingBoundaryEventsOnCompletingActivityState,
                completed);
        defineAbortSequence(abortingActivityWithBoundary, abortingReceiveTask, aborted);
        defineCancelSequence(cancellingActivityWithBoundary, cancellingReceiveTask, cancelled);
    }
}
