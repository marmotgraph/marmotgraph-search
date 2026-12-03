/*
 * Copyright 2024 - 2026 ETH Zurich
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0.
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *   limitations under the License.
 */

import React from 'react';
import renderer, { act } from 'react-test-renderer';
import IframePreview from './IframePreview';

test('IframePreview renders nothing without url', () => {
  const component = renderer.create(<IframePreview />);
  expect(component.toJSON()).toBeNull();
});

test('IframePreview refuses non http(s) urls', () => {
  expect(renderer.create(<IframePreview url="//evil.example.org" />).toJSON()).toBeNull();
  const component = renderer.create(<IframePreview url="javascript:alert(1)" />);
  expect(component.toJSON()).toBeNull();
});

test('IframePreview embeds the url and hides the spinner once loaded', () => {
  const component = renderer.create(<IframePreview url="https://example.org/viewer" title="viewer" />);
  const iframe = component.root.findByType('iframe');
  expect(iframe.props.src).toBe('https://example.org/viewer');
  expect(iframe.props.title).toBe('viewer');
  expect(component.root.findAllByProps({ role: 'status' })).toHaveLength(1);

  act(() => iframe.props.onLoad());

  expect(component.root.findAllByProps({ role: 'status' })).toHaveLength(0);
});
