/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：后处理修复脚本。移除 <script setup> 中残留的 Vue2 选项语法（methods:{}、data:{} 等）。
 *
 * 用法：node scripts/fix-leftover.mjs <src目录>
 */
import fs from 'node:fs'
import path from 'node:path'

const srcDir = process.argv[2]
if (!srcDir) {
  console.error('用法: node scripts/fix-leftover.mjs <src目录>')
  process.exit(1)
}

function walk(dir) {
  const out = []
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, e.name)
    if (e.isDirectory()) out.push(...walk(full))
    else if (e.name.endsWith('.vue')) out.push(full)
  }
  return out
}

function findMatchingClose(s, pos) {
  let depth = 1
  let i = pos
  let inStr = false
  let strCh = ''
  let inLineComment = false
  let inBlockComment = false
  while (i < s.length && depth > 0) {
    const ch = s[i]
    const next = s[i + 1]
    if (inLineComment) {
      if (ch === '\n') inLineComment = false
      i++; continue
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') { inBlockComment = false; i += 2; continue }
      i++; continue
    }
    if (inStr) {
      if (ch === strCh && s[i - 1] !== '\\') inStr = false
      i++; continue
    }
    if (ch === '"' || ch === "'" || ch === '`') { inStr = true; strCh = ch; i++; continue }
    if (ch === '/' && next === '/') { inLineComment = true; i += 2; continue }
    if (ch === '/' && next === '*') { inBlockComment = true; i += 2; continue }
    if (ch === '(' || ch === '{' || ch === '[') depth++
    else if (ch === ')' || ch === '}' || ch === ']') depth--
    i++
  }
  return i - 1
}

const LEFTOVER_KEYS = ['methods', 'computed', 'watch', 'data', 'props', 'components']

const files = walk(srcDir)
let fixed = 0
for (const f of files) {
  const raw = fs.readFileSync(f, 'utf8')
  const scriptMatch = raw.match(/<script[^>]*>([\s\S]*?)<\/script>/i)
  if (!scriptMatch) continue
  const scriptContent = scriptMatch[1]
  if (!scriptContent.includes('setup')) continue

  let s = scriptContent
  let changed = false

  // 调试：检查是否包含 methods:
  if (s.includes('methods:')) {
    console.log(`  [debug] ${path.relative(srcDir, f)} 含 methods:`)
  }

  for (const key of LEFTOVER_KEYS) {
    // 匹配 key: { 或 key(): {，用 findMatchingClose 做括号匹配
    const re = new RegExp(`${key}\\s*(?:\\(\\s*\\))?\\s*:\\s*\\{`, 'g')
    let m
    let found = false
    while ((m = re.exec(s)) !== null) {
      found = true
      const bracePos = m.index + m[0].length
      const closePos = findMatchingClose(s, bracePos)
      if (closePos > bracePos) {
        s = s.slice(0, m.index) + s.slice(closePos + 1)
        changed = true
        re.lastIndex = 0
        break
      }
    }
    if (found && !changed) {
      // findMatchingClose 失败，跳过
    }
  }

  if (changed) {
    const newRaw = raw.replace(scriptMatch[0], `<script setup lang="ts">\n${s.trim()}\n</script>`)
    fs.writeFileSync(f, newRaw, 'utf8')
    fixed++
    console.log(`${path.relative(srcDir, f)}: 移除残留 Vue2 选项`)
  }
}
console.log(`修复完成: ${fixed} 个文件`)
