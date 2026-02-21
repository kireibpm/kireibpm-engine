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
package org.kireibpm.engine.expression.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import org.kireibpm.engine.expression.ContainerState;
import org.kireibpm.engine.expression.ExpressionExecutorStrategy;
import org.kireibpm.engine.expression.model.SExpression;
import org.kireibpm.engine.tracking.TimeTracker;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * @author Emmanuel Duchastenier
 */
@RunWith(MockitoJUnitRunner.class)
@SuppressWarnings("javadoc")
public class ExpressionServiceImplTest {

    @Mock
    private ExpressionExecutorStrategy expressionExecutorStrategy;

    private ExpressionServiceImpl expressionService;

    @Before
    public void setUp() {
    }

    @Test
    public void evaluateInvalidExpressionFailsAtValidationStep() throws Exception {
        final SExpression expression = mock(SExpression.class);
        final TimeTracker timeTracker = mock(TimeTracker.class);
        expressionService = new ExpressionServiceImpl(true, timeTracker);
        expressionService.setExpressionExecutorStrategy(Arrays.asList(expressionExecutorStrategy));
        expressionService.evaluate(expression, Collections.<String, Object> singletonMap("processDefinitionId", 546l),
                new HashMap<Integer, Object>(0), ContainerState.ACTIVE);
        verify(expressionExecutorStrategy, times(1)).validate(any(SExpression.class));
    }
}
