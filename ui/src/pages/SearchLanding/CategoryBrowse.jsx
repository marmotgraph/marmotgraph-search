/*
 * Copyright 2018 - 2021 Swiss Federal Institute of Technology Lausanne (EPFL)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * This open source software code was developed in part or in whole in the
 * Human Brain Project, funded from the European Union's Horizon 2020
 * Framework Programme for Research and Innovation under
 * Specific Grant Agreements No. 720270, No. 785907, and No. 945539
 * (Human Brain Project SGA1, SGA2 and SGA3).
 *
 */

import React, { useMemo } from 'react';
import { useSelector } from 'react-redux';

import { useGetSearchNewQuery } from '../../services/api';

import './CategoryBrowse.css';

const formatCount = count => {
  const value = Number(count);
  return Number.isFinite(value) ? value.toLocaleString() : '—';
};

const normalize = value => (typeof value === 'string' ? value.trim().toLowerCase() : '');

const keysFor = category => {
  const type = normalize(category.type);
  const label = normalize(category.label);
  const shortName = type.includes('/') ? type.slice(type.lastIndexOf('/') + 1) : type;
  return [type, label, shortName].filter(Boolean);
};

const guideFor = (category, guides) => {
  const keys = new Set(keysFor(category));
  return (Array.isArray(guides) ? guides : []).find(guide => keys.has(normalize(guide?.type)));
};

const trimmed = value => (typeof value === 'string' ? value.trim() : '');

const unitFor = (category, count) => {
  if (!category.unit) {
    return '';
  }
  return Number(count) === 1 && category.unitSingular ? category.unitSingular : category.unit;
};

const CategoryBrowse = ({ intro, guides, onCategorySelect }) => {
  const types = useSelector(state => state.search.types);
  const group = useSelector(state => state.groups.group);

  const { data, isFetching } = useGetSearchNewQuery(
    {
      group,
      q: '',
      type: '',
      size: 1,
      cursor: null,
      payload: {}
    },
    { skip: !types.length || !group }
  );

  const categories = useMemo(() => types.map(type => {
    const guide = guideFor(type, guides);
    const count = data?.types?.[type.type]?.count ?? type.count ?? null;
    const base = {
      ...type,
      count,
      text: trimmed(guide?.text),
      unit: trimmed(guide?.unit),
      unitSingular: trimmed(guide?.unitSingular)
    };
    return { ...base, unitLabel: unitFor(base, count ?? 0) };
  }), [types, data, guides]);

  if (!types.length) {
    return null;
  }

  // The "All" entry (empty type) is offered as a link next to the title;
  // the tiles show the individual categories.
  const allCategory = categories.find(category => !category.type);
  const tiles = categories.filter(category => category.type);
  const allCountKnown = !(isFetching && allCategory?.count == null) && allCategory?.count != null;
  const allLabel = allCategory
    ? `View all${allCountKnown ? ` ${formatCount(allCategory.count)}` : ''} ${allCategory.unitLabel || 'entries'}`
    : '';

  return (
    <section className="kgs-category-browse" aria-labelledby="kgs-category-browse-title">
      <div className="kgs-category-browse__header">
        <h2 id="kgs-category-browse-title" className="kgs-category-browse__title">
          Browse by category
        </h2>
        {allCategory && (
          <button
            type="button"
            className="kgs-category-browse__all"
            onClick={() => onCategorySelect(allCategory.type)}
          >
            {allLabel}
            <span className="kgs-category-browse__all-arrow" aria-hidden="true">→</span>
          </button>
        )}
      </div>
      {typeof intro === 'string' && intro.trim() && (
        <p className="kgs-category-browse__intro">{intro.trim()}</p>
      )}
      <ul className="kgs-category-browse__grid">
        {tiles.map(category => (
          <li key={category.type}>
            <button
              type="button"
              className="kgs-category-browse__box"
              onClick={() => onCategorySelect(category.type)}
            >
              <span className="kgs-category-browse__label">{category.label}</span>
              <span className="kgs-category-browse__count">
                {isFetching && category.count == null ? (
                  '…'
                ) : (
                  <>
                    <span className="kgs-category-browse__number">{formatCount(category.count ?? 0)}</span>
                    {category.unitLabel && (
                      <>
                        {' '}
                        <span className="kgs-category-browse__unit">{category.unitLabel}</span>
                      </>
                    )}
                  </>
                )}
              </span>
              {category.text && (
                <span className="kgs-category-browse__text">{category.text}</span>
              )}
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
};

export default CategoryBrowse;
