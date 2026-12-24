#!/usr/bin/env node

// Checks that docs/README.md lists every design document and that relative links and anchors resolve.

const fs = require('fs');
const path = require('path');

const DOCS = path.join(path.resolve(__dirname, '..'), 'docs');
const INDEX = 'README.md';

function slug(heading) {
  return heading.replace(/\[([^\]]*)\]\([^)]*\)/g, '$1').trim().toLowerCase()
    .replace(/[^\p{L}\p{N}_\- ]/gu, '').replaceAll(' ', '-');
}

const documents = new Map(fs.readdirSync(DOCS)
  .filter(name => name.endsWith('.md'))
  .map(name => [name, fs.readFileSync(path.join(DOCS, name), 'utf8')]));
const anchors = new Map([...documents].map(([name, text]) =>
  [name, new Set([...text.matchAll(/^#+ +(.+?)\r?$/gm)].map(match => slug(match[1])))]));

const errors = [];
const indexed = new Set();
let links = 0;
for (const [name, text] of documents) {
  for (const [, target] of text.matchAll(/\]\(([^)\s]+)\)/g)) {
    if (/^[a-z]+:/i.test(target)) continue;
    links++;
    const [file, anchor] = target.split('#');
    const owner = file || name;
    if (name === INDEX) indexed.add(owner);
    if (!documents.has(owner) && !fs.existsSync(path.join(DOCS, owner))) {
      errors.push(`${name} links to missing file ${target}`);
    } else if (anchor && documents.has(owner) && !anchors.get(owner).has(decodeURIComponent(anchor))) {
      errors.push(`${name} links to missing heading ${target}`);
    }
  }
}
for (const name of documents.keys()) {
  if (name !== INDEX && !indexed.has(name)) errors.push(`${INDEX} does not list ${name}`);
}

if (errors.length) {
  errors.forEach(error => console.error(`DOCS_AUDIT_FAILED ${error}`));
  process.exit(1);
}
console.log(`DOCS_AUDIT_OK documents=${documents.size} links=${links}`);
