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

import { render } from '@testing-library/react';
import React from 'react';
import { MemoryRouter } from 'react-router-dom';

import ColumnPair from './ColumnPair';

const renderPair = section => render(
  <MemoryRouter>
    <ColumnPair section={section} />
  </MemoryRouter>
);

const left = { title: 'Share', text: 'Share your data', cta: { label: 'Share data', url: 'https://example.org/share' } };
const right = { title: 'Register', text: 'Create an account', cta: { label: 'Register', url: 'https://example.org/register' } };

test('renders nothing without a section', () => {
  expect(renderPair(null).container.innerHTML).toBe('');
  expect(renderPair(undefined).container.innerHTML).toBe('');
});

test('renders nothing when both columns are missing or empty', () => {
  expect(renderPair({}).container.innerHTML).toBe('');
  expect(renderPair({ left: null, right: null }).container.innerHTML).toBe('');
  expect(renderPair({ left: { title: '  ' }, right: { cta: { label: 'No url' } } }).container.innerHTML).toBe('');
});

test('renders only the left column when the right one is missing', () => {
  const { container } = renderPair({ left });
  expect(container.querySelectorAll('.kgs-landing-column')).toHaveLength(1);
  expect(container.textContent).toContain('Share your data');
  expect(container.textContent).not.toContain('Create an account');
});

test('renders only the right column when the left one is missing', () => {
  const { container } = renderPair({ right });
  expect(container.querySelectorAll('.kgs-landing-column')).toHaveLength(1);
  expect(container.textContent).toContain('Create an account');
});

test('renders both columns', () => {
  const { container } = renderPair({ left, right });
  expect(container.querySelectorAll('.kgs-landing-column')).toHaveLength(2);
});

test('each part of a column is optional', () => {
  const { container } = renderPair({ left: { text: 'Only text' }, right: { cta: right.cta } });
  expect(container.querySelectorAll('.kgs-landing-column__title')).toHaveLength(0);
  expect(container.querySelectorAll('.kgs-landing-column__text')).toHaveLength(1);
  expect(container.querySelectorAll('a')).toHaveLength(1);
});
