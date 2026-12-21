/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：Vue2 Options API → Vue3 <script setup lang="ts"> 批量转换脚本。
 *
 * 处理模式：
 *  - data() 各字段 → ref（基本类型）/ reactive（对象数组）
 *  - methods → 普通函数，this.xxx → xxx（ref 加 .value，reactive 不加）
 *  - 生命周期钩子 → 从 @dcloudio/uni-app 导入
 *  - computed/watch → computed()/watch()
 *  - props/components → defineProps + import
 *  - this.$set → 直接赋值；this.$emit → emit()；require() → import
 *
 * 用法：node scripts/convert-sfc.mjs <src目录>
 */
import fs from 'node:fs'
import path from 'node:path'

const srcDir = process.argv[2]
if (!srcDir) {
  console.error('用法: node scripts/convert-sfc.mjs <src目录>')
  process.exit(1)
}

const LIFECYCLE_HOOKS = [
  'onLoad', 'onShow', 'onReady', 'onHide', 'onUnload', 'onPullDownRefresh',
  'onReachBottom', 'onShareAppMessage', 'onNavigationBarButtonTap',
  'onNavigationBarTitleInput', 'onBackPress', 'onTabItemTap', 'onResize',
  'onLaunch', 'onError',
]

function walk(dir) {
  const out = []
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, e.name)
    if (e.isDirectory()) out.push(...walk(full))
    else if (e.name.endsWith('.vue') || e.name.endsWith('.nvue')) out.push(full)
  }
  return out
}

/** 从字符串中按括号匹配提取 key: value 对。自动跳过外层 {} 花括号 */
function parseKeyValues(s) {
  const pairs = []
  let pos = 0
  // 跳过前导空白和外层 {
  while (pos < s.length && /\s/.test(s[pos])) pos++
  if (pos < s.length && s[pos] === '{') pos++
  while (pos < s.length) {
    while (pos < s.length && /[\s,]/.test(s[pos])) pos++
    if (pos >= s.length) break
    // 遇到外层闭合 } 直接结束
    if (s[pos] === '}') break
    const m = s.slice(pos).match(/^(\w+)\s*:\s*/)
    if (!m) break
    const key = m[1]
    pos += m[0].length
    let depth = 0
    let valStart = pos
    let inStr = false
    let strCh = ''
    while (pos < s.length) {
      const ch = s[pos]
      if (inStr) {
        if (ch === strCh && s[pos - 1] !== '\\') inStr = false
        pos++
        continue
      }
      if (ch === '"' || ch === "'" || ch === '`') { inStr = true; strCh = ch; pos++; continue }
      if (ch === '{' || ch === '[' || ch === '(') depth++
      else if (ch === '}' || ch === ']' || ch === ')') {
        if (depth === 0) break
        depth--
      } else if (ch === ',' && depth === 0) break
      pos++
    }
    pairs.push([key, s.slice(valStart, pos).trim()])
  }
  return pairs
}

/** 提取 value 体内的方法块（按顶层 {} 切块） */
function splitBlocks(body) {
  const blocks = []
  let pos = 0
  // 跳过前导空白和可选的外层 {
  while (pos < body.length && /\s/.test(body[pos])) pos++
  if (pos < body.length && body[pos] === '{') pos++
  while (pos < body.length) {
    while (pos < body.length && /[\s,]/.test(body[pos])) pos++
    if (pos >= body.length) break
    const m = body.slice(pos).match(/^(\w+)\s*(?:\(\s*([^)]*)\s*\)|\s*:\s*function\s*\(\s*([^)]*)\s*\)|\s*:\s*\(\s*([^)]*)\s*\))\s*\{/)
    if (!m) break
    const name = m[1]
    const args = (m[2] ?? m[3] ?? m[4] ?? '').trim()
    let depth = 1
    pos += m[0].length
    let inStr = false
    let strCh = ''
    let inLineComment = false
    let inBlockComment = false
    const innerStart = pos
    while (pos < body.length && depth > 0) {
      const ch = body[pos]
      const next = body[pos + 1]
      if (inLineComment) {
        if (ch === '\n') inLineComment = false
        pos++
        continue
      }
      if (inBlockComment) {
        if (ch === '*' && next === '/') { inBlockComment = false; pos += 2; continue }
        pos++
        continue
      }
      if (inStr) {
        if (ch === strCh && body[pos - 1] !== '\\') inStr = false
        pos++
        continue
      }
      if (ch === '"' || ch === "'" || ch === '`') { inStr = true; strCh = ch; pos++; continue }
      if (ch === '/' && next === '/') { inLineComment = true; pos += 2; continue }
      if (ch === '/' && next === '*') { inBlockComment = true; pos += 2; continue }
      if (ch === '(' || ch === '{' || ch === '[') depth++
      else if (ch === ')' || ch === '}' || ch === ']') depth--
      pos++
    }
    blocks.push({ name, args, inner: body.slice(innerStart, pos - 1) })
  }
  return blocks
}

/** 从字符串中跳过空白，返回下一个非空白字符位置 */
function skipWs(s, pos) {
  while (pos < s.length && /\s/.test(s[pos])) pos++
  return pos
}

/** 从 pos 开始做括号匹配，返回匹配的闭合括号位置（含），跳过字符串和注释 */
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
      i++
      continue
    }
    if (inBlockComment) {
      if (ch === '*' && next === '/') { inBlockComment = false; i += 2; continue }
      i++
      continue
    }
    if (inStr) {
      if (ch === strCh && s[i - 1] !== '\\') inStr = false
      i++
      continue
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

/** 提取 value 体内的块（methods/computed/watch），按 name(args) { 或 name: function(args) { 匹配 */
function extractBlocks(body) {
  const blocks = []
  let pos = 0
  pos = skipWs(body, pos)
  if (pos < body.length && body[pos] === '{') pos++
  while (pos < body.length) {
    pos = skipWs(body, pos)
    // 跳过方法之间的逗号
    while (pos < body.length && body[pos] === ',') pos++
    pos = skipWs(body, pos)
    if (pos >= body.length) break
    if (body[pos] === '}') break
    const m = body.slice(pos).match(/^(\w+)\s*(?:\s*:\s*function\s*)?\(\s*([^)]*)\s*\)\s*\{/)
    if (!m) break
    const name = m[1]
    const args = (m[2] ?? '').trim()
    const bodyStart = pos + m[0].length
    const bodyEnd = findMatchingClose(body, bodyStart)
    blocks.push({ name, args, inner: body.slice(bodyStart, bodyEnd) })
    pos = bodyEnd + 1
  }
  return blocks
}

/** 从 s 中提取 optionName 后的 {...} 体（用 findMatchingClose 做括号匹配，避免非贪婪正则截断） */
function extractOptionBody(s, optionName) {
  const idx = s.indexOf(optionName)
  if (idx < 0) return null
  // 跳过 optionName 后的空白和冒号，找到 {
  let pos = idx + optionName.length
  while (pos < s.length && /[\s:]/.test(s[pos])) pos++
  if (pos >= s.length || s[pos] !== '{') return null
  const closePos = findMatchingClose(s, pos)
  if (closePos < 0 || closePos >= s.length) return null
  // 返回 { 到 } 之间的内容（含外层花括号）
  return s.slice(pos, closePos + 1)
}

/** 去掉值两端的外层花括号 */
function stripOuterBraces(s) {
  s = s.trim()
  s = s.replace(/^\{/, '').replace(/\}\s*$/, '').trim()
  return s
}

function convertScript(scriptContent) {
  let s = scriptContent.trim()
  s = s.replace(/export\s+default\s*/, '')

  const options = {}
  const imports = []

  // props
  const propsBody = extractOptionBody(s, 'props')
  if (propsBody) {
    options.props = propsBody.replace(/,\s*$/, '')
  }
  // components
  const compBody = extractOptionBody(s, 'components')
  if (compBody) {
    options.components = stripOuterBraces(compBody.replace(/,\s*$/, ''))
  }
  // data() — 用正则定位 data() {，再用 findMatchingClose 提取函数体
  const dataRegex = /data\s*\(\s*\)\s*\{/
  const dataMatch = s.match(dataRegex)
  if (dataMatch) {
    const bracePos = dataMatch.index + dataMatch[0].length - 1
    const closeBrace = findMatchingClose(s, bracePos)
    if (closeBrace >= 0) {
      let dataBody = s.slice(bracePos + 1, closeBrace).replace(/^\s*return\s*/, '').trim()
      options.data = dataBody
    }
  }
  // computed
  const computedBody = extractOptionBody(s, 'computed')
  if (computedBody) {
    options.computed = stripOuterBraces(computedBody.replace(/,\s*$/, ''))
  }
  // watch
  const watchBody = extractOptionBody(s, 'watch')
  if (watchBody) {
    options.watch = stripOuterBraces(watchBody.replace(/,\s*$/, ''))
  }
  // methods
  const methodsBody = extractOptionBody(s, 'methods')
  if (methodsBody) {
    options.methods = methodsBody.replace(/,\s*$/, '').trim()
  }

  // 收集 require
  const allText = [options.data, options.methods, options.computed, options.watch].filter(Boolean).join('\n')
  const reqRe = /require\(\s*['"]([^'"]+)['"]\s*\)/g
  let rm
  while ((rm = reqRe.exec(allText)) !== null) {
    const r = rm[1]
    // 去掉扩展名，Vite/TS 会自动解析 .ts
    const mod = r.replace(/\.(js|ts)$/, '')
    const varName = 'req_' + path.basename(r).replace(/[^a-zA-Z0-9]/g, '_')
    imports.push(`import * as ${varName} from '${mod}'`)
  }

  // components → import
  if (options.components) {
    for (const [name, val] of parseKeyValues(options.components)) {
      imports.push(`import ${name} from '${val.replace(/^["']|["']$/g, '')}'`)
    }
  }

  const out = []

  // 先处理 data，记录字段类型
  const fieldTypes = {} // name → 'ref' | 'reactive'
  if (options.data) {
    for (const [key, val] of parseKeyValues(options.data)) {
      if (/^[[{]/.test(val)) {
        out.push(`const ${key} = reactive(${val})`)
        fieldTypes[key] = 'reactive'
      } else {
        out.push(`const ${key} = ref(${val})`)
        fieldTypes[key] = 'ref'
      }
    }
  }

  // 生成 this.xxx → xxx 的替换函数
  const privateFields = new Set()
  let usesRequest = false
  let usesUtils = false
  function replaceThis(code) {
    // $set → 直接赋值
    code = code.replace(/this\.\$set\(\s*([^,]+),\s*([^,]+),\s*([^)]+)\)/g, (m, obj, key, val) => {
      return replaceThis(obj.trim()) + '.' + key.trim() + ' = ' + val.trim()
    })
    // $emit → emit
    code = code.replace(/this\.\$emit\(/g, 'emit(')
    // $store.state → storeState
    code = code.replace(/this\.\$store\.state\.?/g, 'storeState.')
    code = code.replace(/this\.\$store\./g, 'storeState.')
    // this.request( → request(（全局属性，需导入 requestFn）
    if (code.includes('this.request(')) {
      usesRequest = true
      code = code.replace(/this\.request\(/g, 'request(')
    }
    // this.utils → utils（全局属性，需导入 utils）
    if (code.includes('this.utils')) {
      usesUtils = true
      code = code.replace(/\bthis\.utils\b/g, 'utils')
    }
    // this.xxx → xxx（ref 加 .value，reactive 不加）
    code = code.replace(/\bthis\.(\w+)/g, (m, name) => {
      if (name === 'request' || name === 'utils') return name
      if (fieldTypes[name] === 'ref') return name + '.value'
      // 私有字段（_开头，不在 data 中）记录下来，稍后声明
      if (name.startsWith('_') && !fieldTypes[name]) privateFields.add(name)
      return name
    })
    // 独立 this → 删除
    code = code.replace(/\bthis\b\s*,\s*/g, '')
    code = code.replace(/=\s*this\b/g, '= this')
    return code
  }

  // computed
  if (options.computed) {
    for (const blk of extractBlocks(options.computed)) {
      out.push(`const ${blk.name} = computed(() => {`)
      out.push(replaceThis(blk.inner))
      out.push('})')
    }
  }

  // watch
  if (options.watch) {
    for (const blk of extractBlocks(options.watch)) {
      out.push(`watch(${blk.name}, () => {`)
      out.push(replaceThis(blk.inner))
      out.push('})')
    }
  }

  // methods → function
  if (options.methods) {
    for (const blk of extractBlocks(options.methods)) {
      out.push(`function ${blk.name}(${blk.args}) {`)
      out.push(replaceThis(blk.inner))
      out.push('}')
    }
  }

  // 生命周期 — 直接正则搜索每个钩子，用 findMatchingClose 提取函数体
  const usedHooks = []
  for (const hook of LIFECYCLE_HOOKS) {
    const hookRegex = new RegExp(`\\b${hook}\\s*\\(\\s*[^)]*\\)\\s*\\{`)
    const hookMatch = s.match(hookRegex)
    if (hookMatch) {
      const bracePos = hookMatch.index + hookMatch[0].length - 1
      const closeBrace = findMatchingClose(s, bracePos)
      if (closeBrace >= 0) {
        usedHooks.push(hook)
        out.push(`${hook}(() => {`)
        out.push(replaceThis(s.slice(bracePos + 1, closeBrace)))
        out.push('})')
      }
    }
  }

  // props → defineProps
  if (options.props) {
    out.push(`const props = defineProps(${options.props})`)
  }

  // 私有字段声明（_xxx，Vue2 里挂在 this 上，Vue3 需显式声明）
  for (const f of privateFields) {
    out.push(`let ${f}: ReturnType<typeof setTimeout> | null = null`)
  }

  // 后处理：移除 out 中残留的 Vue2 选项语法（methods:{}/computed:{}/watch:{}/data:{} 等）
  const bodyStr = out.join('\n')
  for (const key of ['methods', 'computed', 'watch']) {
    const re = new RegExp(`${key}\\s*:\\s*\\{`, 'g')
    let m
    while ((m = re.exec(bodyStr)) !== null) {
      const bracePos = m.index + m[0].length
      const closePos = findMatchingClose(bodyStr, bracePos)
      if (closePos > bracePos) {
        const before = bodyStr.slice(0, m.index)
        const after = bodyStr.slice(closePos + 1)
        // 重新构造 out 数组
        out.length = 0
        out.push(before + after)
        break
      }
    }
  }

  return { imports, body: out.join('\n'), usedHooks, usesRequest, usesUtils }
}

function convertFile(filePath) {
  const raw = fs.readFileSync(filePath, 'utf8')
  const scriptMatch = raw.match(/<script[^>]*>([\s\S]*?)<\/script>/i)
  if (!scriptMatch) return null
  const scriptContent = scriptMatch[1]
  if (scriptContent.includes('setup')) return null
  if (!scriptContent.includes('export default')) return null

  const converted = convertScript(scriptContent)
  if (!converted) return null

  const hooks = [...new Set(converted.usedHooks)]
  const importLines = []
  importLines.push(`import { ref, reactive, computed, watch } from 'vue'`)
  if (hooks.length) importLines.push(`import { ${hooks.join(', ')} } from '@dcloudio/uni-app'`)
  if (converted.usesRequest) importLines.push(`import { requestFn as request } from '@/utils/request'`)
  if (converted.usesUtils) importLines.push(`import * as utils from '@/utils/utils'`)
  for (const imp of converted.imports) importLines.push(imp)

  let newScript = importLines.join('\n') + '\n\n' + converted.body

  if (newScript.includes('storeState')) {
    importLines.push(`import { state as storeState } from '@/store'`)
    newScript = importLines.join('\n') + '\n\n' + converted.body
  }

  // 检测 emit 使用，加 defineEmits
  if (newScript.includes('emit(') && !newScript.includes('defineEmits')) {
    const emitLine = `const emit = defineEmits<{ (e: string, ...args: unknown[]): void }>()`
    newScript = newScript.replace(/const props = defineProps/, emitLine + '\nconst props = defineProps')
    if (!newScript.includes('defineEmits')) newScript = emitLine + '\n' + newScript
  }

  const newRaw = raw.replace(scriptMatch[0], `<script setup lang="ts">\n${newScript}\n</script>`)
  // upx → rpx（uni-app Vue3 标准单位）
  return newRaw.replace(/(\d+)upx/g, '$1rpx')
}

const files = walk(srcDir)
let converted = 0
let skipped = 0
const errors = []
for (const f of files) {
  try {
    const result = convertFile(f)
    if (result === null) { skipped++; continue }
    fs.writeFileSync(f, result, 'utf8')
    converted++
  } catch (e) {
    errors.push(`${path.relative(srcDir, f)}: ${e.message}`)
  }
}
console.log(`转换完成: ${converted} 个, 跳过 ${skipped} 个, 错误 ${errors.length} 个`)
if (errors.length) {
  console.log('错误(前20):')
  errors.slice(0, 20).forEach((e) => console.log('  ' + e))
}
