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
package org.kireibpm.engine.bar;

import org.kireibpm.engine.bpm.bar.BusinessArchive;
import org.kireibpm.engine.bpm.bar.InvalidBusinessArchiveFormatException;
import org.kireibpm.engine.commons.exceptions.SAlreadyExistsException;
import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.commons.exceptions.SObjectCreationException;
import org.kireibpm.engine.commons.exceptions.SObjectModificationException;
import org.kireibpm.engine.core.process.definition.exception.SProcessDefinitionNotFoundException;
import org.kireibpm.engine.core.process.definition.model.SProcessDefinition;

/**
 * @author Baptiste Mesta
 */
public interface BusinessArchiveService {

    SProcessDefinition deploy(BusinessArchive businessArchive) throws SObjectCreationException, SAlreadyExistsException;

    BusinessArchive export(long processDefinitionId) throws SBonitaException, InvalidBusinessArchiveFormatException;

    void delete(long processDefinitionId) throws SProcessDefinitionNotFoundException, SObjectModificationException;
}
