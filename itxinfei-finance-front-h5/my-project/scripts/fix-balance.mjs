/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：后处理修复脚本。扫描 <script setup> 内容，用括号平衡器补全被截断的闭合括号。
 *
 * 用法：node scripts/fix-balance.mjs <src目录>
 */
import fs from 'node:fs'
import path from 'node:path'

const srcDir = process.argv[2]
if (!srcDir) {
  console.error('用法: node scripts/fix-balance.mjs <src目录>')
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

/** 扫描字符串，返回需要补全的闭合括号列表 */
function balanceScript(code) {
  const stack = []
  let inStr = false
  let strCh = ''
  let inLineComment = false
  let inBlockComment = false
  for (let i = 0; i < code.length; i++) {
    const ch = code[i]
    const next = code[i + 1]
    if (inLineComment) {
      if (ch === '\n') inLineComment = false
      continue
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') { inBlockComment = false; i++ }
      continue
    }
    if (inStr) {
      if (ch === strCh && code[i - 1] !== '\\') inStr = false
      continue
    }
    if (ch === '"' || ch === "'" || ch === '`') { inStr = true; strCh = ch; continue }
    if (ch === '/' && next === '/') { inLineComment = true; i++; continue }
    if (ch === '/' && next === '*') { inBlockComment = true; i++; continue }
    if (ch === '(' || ch === '{' || ch === '[') stack.push(ch)
    else if (ch === ')' || ch === '}' || ch === ']') {
      const open = stack[stack.length - 1]
      if ((ch === ')' && open === '(') || (ch === '}' && open === '{') || (ch === ']' && open === '[')) {
        stack.pop()
      }
      // 不匹配的闭合括号不弹出栈，保留未闭合的开括号
    }
  }
  // 栈里剩下的是未闭合的开括号，按逆序补全
  const closers = []
  for (let i = stack.length - 1; i >= 0; i--) {
    if (stack[i] === '(') closers.push(')')
    else if (stack[i] === '{') closers.push('}')
    else if (stack[i] === '[') closers.push(']')
  }
  return closers
}

const files = walk(srcDir)
let fixed = 0
for (const f of files) {
  const raw = fs.readFileSync(f, 'utf8')
  const scriptMatch = raw.match(/<script[^>]*>([\s\S]*?)<\/script>/i)
  if (!scriptMatch) continue
  const scriptContent = scriptMatch[1]
  if (!scriptContent.includes('setup')) continue

  const closers = balanceScript(scriptContent)
  if (closers.length === 0) continue

  const newScript = scriptContent.trimEnd() + '\n' + closers.join('') + '\n'
  const newRaw = raw.replace(scriptMatch[0], `<script setup lang="ts">\n${newScript}</script>`)
  fs.writeFileSync(f, newRaw, 'utf8')
  fixed++
  console.log(`${path.relative(srcDir, f)}: 补全 ${closers.length} 个闭合括号 ${closers.join('')}`)
}
console.log(`修复完成: ${fixed} 个文件`)
