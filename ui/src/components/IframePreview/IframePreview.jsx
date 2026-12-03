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
import React, { useState } from 'react';

// Only allow http(s) and same-origin relative urls (e.g. no "javascript:" or "data:" sources)
const isEmbeddableUrl = url => typeof url === 'string' && /^(https?:\/\/|\/(?!\/))/i.test(url.trim());

const IframePreview = ({ url, title, height = 850 }) => {

  const [loading, setLoading] = useState(true);

  if (!url || !isEmbeddableUrl(url)) {
    return null;
  }

  const handleOnLoad = () => setLoading(false);

  return (
    <>
      {loading && (
        <>
          <div className="spinner-border spinner-border-sm" role="status" />
          &nbsp;Retrieving {title?title:'content'}...
        </>
      )}
      <iframe src={url} title={title?title:url} height={height} style={{width: '100%', border: 0}} onLoad={handleOnLoad} allowFullScreen />
      <div className="field-value">
        <a href={url} target="_blank" rel="noreferrer">Open in a new tab</a>
      </div>
    </>
  );
};

export default IframePreview;
