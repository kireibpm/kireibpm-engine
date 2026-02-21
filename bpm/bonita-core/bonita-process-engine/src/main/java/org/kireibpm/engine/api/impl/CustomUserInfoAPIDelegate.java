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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.kireibpm.engine.identity.CustomUserInfo;
import org.kireibpm.engine.identity.CustomUserInfoValue;
import org.kireibpm.engine.identity.IdentityService;
import org.kireibpm.engine.identity.SIdentityException;
import org.kireibpm.engine.identity.model.SCustomUserInfoDefinition;
import org.kireibpm.engine.identity.model.SCustomUserInfoValue;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.service.ModelConvertor;

/**
 * @author Vincent Elcrin
 */
public class CustomUserInfoAPIDelegate {

    private final IdentityService service;

    public CustomUserInfoAPIDelegate(final IdentityService service) {
        this.service = service;
    }

    public List<CustomUserInfo> list(final long userId, final int startIndex, final int maxResult)
            throws SIdentityException, SBonitaReadException {
        List<SCustomUserInfoDefinition> definitions = service.getCustomUserInfoDefinitions(startIndex, maxResult);
        if (definitions.size() == 0) {
            return Collections.emptyList();
        }
        Map<Long, CustomUserInfoValue> values = transform(searchCorrespondingValues(userId, definitions));
        List<CustomUserInfo> info = new ArrayList<CustomUserInfo>();
        for (SCustomUserInfoDefinition definition : definitions) {
            info.add(new CustomUserInfo(userId, ModelConvertor.convert(definition), values.get(definition.getId())));
        }
        return info;
    }

    private Map<Long, CustomUserInfoValue> transform(final List<SCustomUserInfoValue> values) {
        Map<Long, CustomUserInfoValue> map = new HashMap<Long, CustomUserInfoValue>();
        for (SCustomUserInfoValue value : values) {
            map.put(value.getDefinitionId(), ModelConvertor.convert(value));
        }
        return map;
    }

    private List<SCustomUserInfoValue> searchCorrespondingValues(final long userId,
            final List<SCustomUserInfoDefinition> definitions)
            throws SBonitaReadException {
        return service.getCustomUserInfoValueOfUserAndDefinitions(userId, getIds(definitions));
    }

    private List<Long> getIds(final List<SCustomUserInfoDefinition> definitions) {
        List<Long> ids = new ArrayList<Long>(definitions.size());
        for (SCustomUserInfoDefinition definition : definitions) {
            ids.add(definition.getId());
        }
        return ids;
    }
}
