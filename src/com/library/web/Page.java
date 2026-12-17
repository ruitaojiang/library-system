package com.library.web;

/**
 * 内嵌的单页界面。
 * <p>
 * 页面以字符串常量直接打包进程序，不需要额外的静态资源目录，
 * 因此编译出的 class 文件拷到任何一台机器上都能独立运行 Web 模式。
 * 前端只调用 /api/* 接口，不含任何业务规则。
 */
final class Page {

    private Page() {
    }

    static final String HTML = """
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>图书管理系统</title>
<style>
*{box-sizing:border-box}
:root{
  --bg:#f2f4f8;--panel:#fff;--line:#e3e8ef;--text:#1c2530;--muted:#7a8794;
  --brand:#3b6ef6;--brand-dark:#2a55c9;--green:#12a150;--red:#e0364f;--amber:#e0871a;
  --shadow:0 1px 2px rgba(16,24,40,.05),0 8px 24px rgba(16,24,40,.06);--radius:12px;
}
body{margin:0;background:var(--bg);color:var(--text);font:14px/1.6 -apple-system,BlinkMacSystemFont,"Segoe UI","PingFang SC","Microsoft YaHei",sans-serif}
header{background:#fff;border-bottom:1px solid var(--line);padding:12px 28px;display:flex;align-items:center;justify-content:space-between;gap:20px;position:sticky;top:0;z-index:20}
.brand{display:flex;align-items:center;gap:12px}
.brand .logo{font-size:26px;line-height:1}
.brand h1{margin:0;font-size:16px;font-weight:600;letter-spacing:.3px}
.brand p{margin:0;font-size:12px;color:var(--muted)}
nav{display:flex;gap:4px;background:#f4f6fa;padding:4px;border-radius:10px;flex-wrap:wrap}
.tab{border:0;background:transparent;padding:8px 16px;border-radius:8px;font:inherit;font-size:13.5px;color:var(--muted);cursor:pointer;transition:.15s}
.tab:hover{color:var(--text)}
.tab.active{background:#fff;color:var(--brand);box-shadow:0 1px 3px rgba(16,24,40,.1);font-weight:600}
main{padding:22px 28px 60px;max-width:1320px;margin:0 auto}
.view{display:none}
.view.active{display:block;animation:fade .18s ease}
@keyframes fade{from{opacity:0;transform:translateY(4px)}to{opacity:1;transform:none}}
.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:14px;margin-bottom:18px}
.card{background:#fff;border:1px solid var(--line);border-radius:var(--radius);padding:15px 18px;box-shadow:var(--shadow)}
.card .k{font-size:12px;color:var(--muted);margin-bottom:4px}
.card .v{font-size:23px;font-weight:700;letter-spacing:.5px;font-variant-numeric:tabular-nums}
.card .v small{font-size:12px;font-weight:500;color:var(--muted);margin-left:3px}
.panel{background:#fff;border:1px solid var(--line);border-radius:var(--radius);padding:16px 20px;box-shadow:var(--shadow);margin-bottom:18px;overflow:hidden}
.panel h2{margin:0 0 14px;font-size:14.5px;font-weight:600;display:flex;align-items:center;gap:8px}
.panel h2::before{content:"";width:3px;height:14px;border-radius:2px;background:var(--brand)}
.grid2{display:grid;grid-template-columns:1fr 1fr;gap:18px}
@media(max-width:900px){.grid2{grid-template-columns:1fr}}
.bar-row{display:flex;align-items:center;gap:10px;margin:9px 0}
.bar-row .name{width:110px;flex:none;font-size:13px;color:var(--muted);overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
.bar-row .track{flex:1;height:8px;background:#eef1f6;border-radius:99px;overflow:hidden}
.bar-row .fill{height:100%;border-radius:99px;background:linear-gradient(90deg,#5b8cff,#3b6ef6)}
.bar-row .num{width:40px;text-align:right;font-size:13px;color:var(--muted);font-variant-numeric:tabular-nums}
.toolbar{display:flex;gap:10px;flex-wrap:wrap;align-items:center;margin-bottom:16px}
input,select{font:inherit;color:inherit;background:#fff;border:1px solid var(--line);border-radius:8px;padding:8px 12px;outline:none;transition:.15s}
input:focus,select:focus{border-color:var(--brand);box-shadow:0 0 0 3px rgba(59,110,246,.12)}
.toolbar input{min-width:260px}
.btn{font:inherit;border:1px solid var(--line);background:#fff;color:var(--text);padding:8px 14px;border-radius:8px;cursor:pointer;transition:.15s;white-space:nowrap}
.btn:hover{border-color:#c6d1e2;background:#f7f9fc}
.btn.primary{background:var(--brand);border-color:var(--brand);color:#fff}
.btn.primary:hover{background:var(--brand-dark);border-color:var(--brand-dark)}
.btn.mini{padding:3px 10px;font-size:12.5px;border-radius:6px;margin-right:4px}
.btn.danger{color:var(--red);border-color:#f2ccd3}
.btn.danger:hover{background:#fdf1f3}
table{width:100%;border-collapse:collapse;font-size:13.5px}
th{text-align:left;font-weight:600;color:var(--muted);font-size:12px;padding:10px 12px;background:#fafbfd;border-bottom:1px solid var(--line);white-space:nowrap}
td{padding:10px 12px;border-bottom:1px solid #f2f5f9;vertical-align:middle}
tbody tr:hover{background:#f8faff}
.sub{font-size:12px;color:var(--muted)}
.ops{white-space:nowrap}
.tag{display:inline-block;padding:1px 9px;border-radius:99px;font-size:12px;line-height:20px;white-space:nowrap}
.tag.green{background:#e6f7ee;color:#0e8a44}
.tag.red{background:#fdecef;color:#c92a44}
.tag.gray{background:#eef1f6;color:#68758a}
.tag.amber{background:#fdf3e3;color:#b5711a}
.tag.blue{background:#eaf1fe;color:#2a55c9}
.empty{text-align:center;color:var(--muted);padding:34px 0;font-size:13px}
.hidden{display:none!important}
.modal{position:fixed;inset:0;background:rgba(16,24,40,.45);display:flex;align-items:center;justify-content:center;z-index:50;padding:20px}
.modal-box{background:#fff;border-radius:14px;width:min(640px,100%);max-height:88vh;overflow:auto;box-shadow:0 24px 60px rgba(16,24,40,.24)}
.modal-head{display:flex;align-items:center;justify-content:space-between;padding:14px 20px;border-bottom:1px solid var(--line);position:sticky;top:0;background:#fff}
.modal-head h3{margin:0;font-size:15px}
.close{border:0;background:transparent;font-size:22px;line-height:1;color:var(--muted);cursor:pointer;padding:0 4px}
.close:hover{color:var(--text)}
#modalBody{padding:18px 20px}
.form-grid{display:grid;grid-template-columns:1fr 1fr;gap:14px}
.form-grid label{display:flex;flex-direction:column;gap:6px;font-size:12.5px;color:var(--muted)}
.form-grid label.full{grid-column:1/-1}
.form-grid input,.form-grid select{width:100%}
.modal-foot{display:flex;justify-content:flex-end;gap:10px;margin-top:20px}
.toast{position:fixed;left:50%;bottom:34px;transform:translate(-50%,16px);background:#1c2530;color:#fff;padding:11px 20px;border-radius:10px;font-size:13.5px;opacity:0;pointer-events:none;transition:.25s;z-index:80;box-shadow:0 12px 30px rgba(16,24,40,.28);max-width:78vw}
.toast.show{opacity:1;transform:translate(-50%,0)}
.toast.error{background:#c92a44}
.hint{color:var(--muted);font-size:12.5px}
footer{padding:22px 28px 34px;text-align:center;font-size:12.5px;color:var(--muted)}
footer a{color:var(--brand);text-decoration:none}
footer a:hover{text-decoration:underline}
footer .sep{margin:0 6px;opacity:.5}
</style>
</head>
<body>

<header>
  <div class="brand">
    <span class="logo">&#128218;</span>
    <div>
      <h1>图书管理系统</h1>
      <p id="metaInfo">Library Management System</p>
    </div>
  </div>
  <nav>
    <button class="tab active" data-view="dashboard">概览</button>
    <button class="tab" data-view="books">图书管理</button>
    <button class="tab" data-view="readers">读者管理</button>
    <button class="tab" data-view="records">借阅管理</button>
  </nav>
</header>

<main>

  <!-- ==================== 概览 ==================== -->
  <section id="view-dashboard" class="view active">
    <div class="cards" id="statCards"></div>
    <div class="grid2">
      <div class="panel"><h2>分类馆藏分布（册）</h2><div id="categoryList"></div></div>
      <div class="panel"><h2>热门图书 TOP5（次）</h2><div id="topBooks"></div></div>
    </div>
    <div class="panel"><h2>读者类型分布（人）</h2><div id="readerTypeList"></div></div>
  </section>

  <!-- ==================== 图书 ==================== -->
  <section id="view-books" class="view">
    <div class="toolbar">
      <input id="bookKeyword" placeholder="搜索书名 / 作者 / ISBN / 出版社" onkeydown="if(event.key==='Enter')loadBooks()">
      <select id="bookCategory" onchange="loadBooks()"></select>
      <button class="btn primary" onclick="loadBooks()">搜索</button>
      <button class="btn" onclick="openBookForm(null)">+ 新增图书</button>
    </div>
    <div class="panel">
      <div id="bookTable"><div class="empty">加载中...</div></div>
    </div>
  </section>

  <!-- ==================== 读者 ==================== -->
  <section id="view-readers" class="view">
    <div class="toolbar">
      <input id="readerKeyword" placeholder="搜索姓名 / 编号 / 手机号" onkeydown="if(event.key==='Enter')loadReaders()">
      <button class="btn primary" onclick="loadReaders()">搜索</button>
      <button class="btn" onclick="openReaderForm(null)">+ 新增读者</button>
    </div>
    <div class="panel">
      <div id="readerTable"><div class="empty">加载中...</div></div>
    </div>
  </section>

  <!-- ==================== 借阅 ==================== -->
  <section id="view-records" class="view">
    <div class="panel">
      <h2>办理借书</h2>
      <div class="toolbar" style="margin-bottom:0">
        <input id="borrowReader" placeholder="读者编号 / 手机号">
        <input id="borrowBook" placeholder="图书编号 / ISBN">
        <button class="btn primary" onclick="doBorrow()">借出</button>
        <span class="hint">借期与额度由读者类型决定，逾期会进入黑名单</span>
      </div>
    </div>
    <div class="toolbar">
      <select id="recordStatus" onchange="loadRecords()">
        <option value="">全部状态</option>
        <option value="BORROWED">借阅中</option>
        <option value="OVERDUE">已逾期</option>
        <option value="RETURNED">已归还</option>
      </select>
      <input id="recordKeyword" placeholder="搜索书名 / 读者 / 记录号" onkeydown="if(event.key==='Enter')loadRecords()">
      <button class="btn" onclick="loadRecords()">查询</button>
    </div>
    <div class="panel">
      <div id="recordTable"><div class="empty">加载中...</div></div>
    </div>
  </section>

</main>

<footer>
  <div>图书管理系统 <span id="footVersion"></span><span class="sep">·</span>作者 <span id="footAuthor"></span><span class="sep">·</span><a id="footRepo" href="#" target="_blank" rel="noopener">GitHub 仓库</a></div>
</footer>

<div id="modal" class="modal hidden">
  <div class="modal-box">
    <div class="modal-head">
      <h3 id="modalTitle">编辑</h3>
      <button class="close" onclick="closeModal()">&times;</button>
    </div>
    <div id="modalBody"></div>
  </div>
</div>

<div id="toast" class="toast"></div>

<script>
var state = { books: {}, readers: {}, readerTypes: [] };

/* ---------- 基础工具 ---------- */

function esc(s) {
  return String(s === null || s === undefined ? '' : s).replace(/[&<>"']/g, function (c) {
    return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
  });
}

function api(path, params) {
  var body = new URLSearchParams(params || {}).toString();
  return fetch(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
    body: body
  }).then(function (resp) {
    if (!resp.ok) throw new Error('请求失败（HTTP ' + resp.status + '）');
    return resp.json();
  }).then(function (json) {
    if (json.code !== 0) throw new Error(json.msg || '操作失败');
    return json.data;
  });
}

var toastTimer = null;
function toast(message, isError) {
  var el = document.getElementById('toast');
  el.textContent = message;
  el.className = 'toast show' + (isError ? ' error' : '');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(function () { el.className = 'toast' + (isError ? ' error' : ''); }, 2800);
}

function val(id) {
  var el = document.getElementById(id);
  return el ? el.value.trim() : '';
}

function fmt(n) {
  return Number(n || 0).toFixed(2);
}

/* ---------- 页签切换 ---------- */

document.querySelectorAll('.tab').forEach(function (btn) {
  btn.addEventListener('click', function () {
    document.querySelectorAll('.tab').forEach(function (b) { b.classList.remove('active'); });
    btn.classList.add('active');
    var view = btn.getAttribute('data-view');
    document.querySelectorAll('.view').forEach(function (v) { v.classList.remove('active'); });
    document.getElementById('view-' + view).classList.add('active');
    if (view === 'dashboard') loadDashboard();
    if (view === 'books') loadBooks();
    if (view === 'readers') loadReaders();
    if (view === 'records') loadRecords();
  });
});

/* ---------- 概览 ---------- */

function statCard(k, v, unit) {
  return '<div class="card"><div class="k">' + k + '</div><div class="v">' + v + '<small>' + unit + '</small></div></div>';
}

function bars(items) {
  if (!items || !items.length) return '<div class="empty">暂无数据</div>';
  var max = 1;
  items.forEach(function (i) { max = Math.max(max, i.count); });
  return items.map(function (i) {
    return '<div class="bar-row">'
      + '<div class="name" title="' + esc(i.name) + '">' + esc(i.name) + '</div>'
      + '<div class="track"><div class="fill" style="width:' + Math.max(3, Math.round(i.count * 100 / max)) + '%"></div></div>'
      + '<div class="num">' + i.count + '</div></div>';
  }).join('');
}

function loadDashboard() {
  api('/api/stats').then(function (s) {
    document.getElementById('statCards').innerHTML =
      statCard('图书种类', s.bookKinds, '种') +
      statCard('馆藏册数', s.bookCopies, '册') +
      statCard('可借册数', s.availableCopies, '册') +
      statCard('读者人数', s.readerCount, '人') +
      statCard('借阅中', s.borrowingCount, '笔') +
      statCard('逾期未还', s.overdueCount, '笔') +
      statCard('累计借阅', s.borrowTotal, '笔');
    document.getElementById('categoryList').innerHTML = bars(s.categories);
    document.getElementById('topBooks').innerHTML = bars(s.topBooks);
    document.getElementById('readerTypeList').innerHTML = bars(s.readerTypes);
  }).catch(function (e) { toast(e.message, true); });
}

/* ---------- 图书 ---------- */

function bookTag(b) {
  if (!b.enabled) return '<span class="tag gray">已下架</span>';
  if (b.available > 0) return '<span class="tag green">可借</span>';
  return '<span class="tag red">已借完</span>';
}

function loadBooks() {
  api('/api/books', { keyword: val('bookKeyword'), category: val('bookCategory') })
    .then(function (list) {
      state.books = {};
      list.forEach(function (b) { state.books[b.id] = b; });
      var box = document.getElementById('bookTable');
      if (!list.length) { box.innerHTML = '<div class="empty">没有符合条件的图书</div>'; return; }
      var html = '<table><thead><tr><th>编号</th><th>书名 / ISBN</th><th>作者</th><th>分类</th>'
        + '<th>定价</th><th>可借 / 总数</th><th>位置</th><th>状态</th><th>操作</th></tr></thead><tbody>';
      list.forEach(function (b) {
        html += '<tr>'
          + '<td class="sub">' + esc(b.id) + '</td>'
          + '<td><strong>' + esc(b.title) + '</strong><div class="sub">' + esc(b.isbn) + '</div></td>'
          + '<td>' + esc(b.author) + '</td>'
          + '<td><span class="tag blue">' + esc(b.category) + '</span></td>'
          + '<td>' + fmt(b.price) + '</td>'
          + '<td>' + b.available + ' / ' + b.total + '</td>'
          + '<td class="sub">' + esc(b.location || '-') + '</td>'
          + '<td>' + bookTag(b) + '</td>'
          + '<td class="ops">'
          + '<button class="btn mini" data-act="edit-book" data-id="' + esc(b.id) + '">编辑</button>'
          + '<button class="btn mini" data-act="toggle-book" data-id="' + esc(b.id) + '">' + (b.enabled ? '下架' : '上架') + '</button>'
          + '<button class="btn mini danger" data-act="delete-book" data-id="' + esc(b.id) + '">删除</button>'
          + '</td></tr>';
      });
      box.innerHTML = html + '</tbody></table>';
    }).catch(function (e) { toast(e.message, true); });
}

document.getElementById('bookTable').addEventListener('click', function (ev) {
  var btn = ev.target.closest('button[data-act]');
  if (!btn) return;
  var id = btn.getAttribute('data-id');
  var act = btn.getAttribute('data-act');
  if (act === 'edit-book') openBookForm(state.books[id]);
  if (act === 'toggle-book') toggleBook(id);
  if (act === 'delete-book') deleteBook(id);
});

function openBookForm(book) {
  var b = book || { isbn: '', title: '', author: '', publisher: '', category: '', price: 0, total: 1, location: '' };
  document.getElementById('modalTitle').textContent = book ? '编辑图书 · ' + book.id : '新增图书';
  document.getElementById('modalBody').innerHTML =
    '<div class="form-grid">'
    + '<label>ISBN / 条码<input id="f_isbn" value="' + esc(b.isbn) + '" placeholder="必填，业务唯一"></label>'
    + '<label>书名<input id="f_title" value="' + esc(b.title) + '" placeholder="必填"></label>'
    + '<label>作者<input id="f_author" value="' + esc(b.author) + '"></label>'
    + '<label>出版社<input id="f_publisher" value="' + esc(b.publisher) + '"></label>'
    + '<label>分类<input id="f_category" value="' + esc(b.category) + '" placeholder="如 计算机 / 文学"></label>'
    + '<label>定价（元）<input id="f_price" type="number" step="0.01" min="0" value="' + b.price + '"></label>'
    + '<label>馆藏总册数<input id="f_total" type="number" min="1" value="' + b.total + '"></label>'
    + '<label>馆藏位置<input id="f_location" value="' + esc(b.location) + '" placeholder="如 A区-03排"></label>'
    + '</div>'
    + '<div class="modal-foot">'
    + '<button class="btn" onclick="closeModal()">取消</button>'
    + '<button class="btn primary" onclick="saveBook(' + (book ? "'" + book.id + "'" : 'null') + ')">保存</button>'
    + '</div>';
  openModal();
}

function saveBook(id) {
  api('/api/books/save', {
    id: id || '',
    isbn: val('f_isbn'),
    title: val('f_title'),
    author: val('f_author'),
    publisher: val('f_publisher'),
    category: val('f_category'),
    price: val('f_price') || '0',
    total: val('f_total') || '1',
    location: val('f_location')
  }).then(function () {
    closeModal();
    toast('保存成功');
    loadBooks();
    loadMeta();
  }).catch(function (e) { toast(e.message, true); });
}

function toggleBook(id) {
  api('/api/books/toggle', { id: id }).then(function (msg) {
    toast(msg);
    loadBooks();
  }).catch(function (e) { toast(e.message, true); });
}

function deleteBook(id) {
  if (!confirm('确认删除该图书？')) return;
  api('/api/books/delete', { id: id }).then(function () {
    toast('删除成功');
    loadBooks();
    loadMeta();
  }).catch(function (e) { toast(e.message, true); });
}

/* ---------- 读者 ---------- */

function loadReaders() {
  api('/api/readers', { keyword: val('readerKeyword') }).then(function (list) {
    state.readers = {};
    list.forEach(function (r) { state.readers[r.id] = r; });
    var box = document.getElementById('readerTable');
    if (!list.length) { box.innerHTML = '<div class="empty">没有符合条件的读者</div>'; return; }
    var html = '<table><thead><tr><th>编号</th><th>姓名</th><th>类型</th><th>手机号</th>'
      + '<th>邮箱</th><th>已借 / 上限</th><th>注册时间</th><th>状态</th><th>操作</th></tr></thead><tbody>';
    list.forEach(function (r) {
      html += '<tr>'
        + '<td class="sub">' + esc(r.id) + '</td>'
        + '<td><strong>' + esc(r.name) + '</strong></td>'
        + '<td><span class="tag blue">' + esc(r.typeLabel) + '</span></td>'
        + '<td>' + esc(r.phone || '-') + '</td>'
        + '<td class="sub">' + esc(r.email || '-') + '</td>'
        + '<td>' + r.borrowingCount + ' / ' + r.maxBorrow + '</td>'
        + '<td class="sub">' + esc(r.registeredAt) + '</td>'
        + '<td>' + (r.enabled ? '<span class="tag green">正常</span>' : '<span class="tag gray">已停用</span>') + '</td>'
        + '<td class="ops">'
        + '<button class="btn mini" data-act="edit-reader" data-id="' + esc(r.id) + '">编辑</button>'
        + '<button class="btn mini" data-act="toggle-reader" data-id="' + esc(r.id) + '">' + (r.enabled ? '停用' : '启用') + '</button>'
        + '<button class="btn mini danger" data-act="delete-reader" data-id="' + esc(r.id) + '">删除</button>'
        + '</td></tr>';
    });
    box.innerHTML = html + '</tbody></table>';
  }).catch(function (e) { toast(e.message, true); });
}

document.getElementById('readerTable').addEventListener('click', function (ev) {
  var btn = ev.target.closest('button[data-act]');
  if (!btn) return;
  var id = btn.getAttribute('data-id');
  var act = btn.getAttribute('data-act');
  if (act === 'edit-reader') openReaderForm(state.readers[id]);
  if (act === 'toggle-reader') toggleReader(id);
  if (act === 'delete-reader') deleteReader(id);
});

function typeOptions(selected) {
  return state.readerTypes.map(function (t) {
    return '<option value="' + t.code + '"' + (t.code === selected ? ' selected' : '') + '>'
      + esc(t.label) + '（' + t.maxBorrow + ' 册 / ' + t.loanDays + ' 天）</option>';
  }).join('');
}

function openReaderForm(reader) {
  var r = reader || { name: '', type: 'PUBLIC', phone: '', email: '' };
  document.getElementById('modalTitle').textContent = reader ? '编辑读者 · ' + reader.id : '新增读者';
  document.getElementById('modalBody').innerHTML =
    '<div class="form-grid">'
    + '<label>姓名<input id="r_name" value="' + esc(r.name) + '" placeholder="必填"></label>'
    + '<label>读者类型<select id="r_type">' + typeOptions(r.type) + '</select></label>'
    + '<label>手机号<input id="r_phone" value="' + esc(r.phone) + '" placeholder="可用于代替编号借书"></label>'
    + '<label>邮箱<input id="r_email" value="' + esc(r.email) + '"></label>'
    + '</div>'
    + '<div class="modal-foot">'
    + '<button class="btn" onclick="closeModal()">取消</button>'
    + '<button class="btn primary" onclick="saveReader(' + (reader ? "'" + reader.id + "'" : 'null') + ')">保存</button>'
    + '</div>';
  openModal();
}

function saveReader(id) {
  api('/api/readers/save', {
    id: id || '',
    name: val('r_name'),
    type: val('r_type'),
    phone: val('r_phone'),
    email: val('r_email')
  }).then(function () {
    closeModal();
    toast('保存成功');
    loadReaders();
  }).catch(function (e) { toast(e.message, true); });
}

function toggleReader(id) {
  api('/api/readers/toggle', { id: id }).then(function (msg) {
    toast(msg);
    loadReaders();
  }).catch(function (e) { toast(e.message, true); });
}

function deleteReader(id) {
  if (!confirm('确认删除该读者？')) return;
  api('/api/readers/delete', { id: id }).then(function () {
    toast('删除成功');
    loadReaders();
  }).catch(function (e) { toast(e.message, true); });
}

/* ---------- 借阅 ---------- */

function statusTag(r) {
  if (r.status === 'RETURNED') return '<span class="tag gray">已归还</span>';
  if (r.status === 'OVERDUE') return '<span class="tag red">逾期 ' + r.overdueDays + ' 天</span>';
  return '<span class="tag green">借阅中</span>';
}

function loadRecords() {
  api('/api/records', { status: val('recordStatus'), keyword: val('recordKeyword') })
    .then(function (list) {
      var box = document.getElementById('recordTable');
      if (!list.length) { box.innerHTML = '<div class="empty">暂无借阅记录</div>'; return; }
      var html = '<table><thead><tr><th>记录号</th><th>图书</th><th>读者</th><th>借出</th>'
        + '<th>应还</th><th>归还</th><th>状态</th><th>续借</th><th>罚金</th><th>操作</th></tr></thead><tbody>';
      list.forEach(function (r) {
        html += '<tr>'
          + '<td class="sub">' + esc(r.id) + '</td>'
          + '<td><strong>' + esc(r.bookTitle) + '</strong><div class="sub">' + esc(r.bookIsbn) + '</div></td>'
          + '<td>' + esc(r.readerName) + '<div class="sub">' + esc(r.readerId) + '</div></td>'
          + '<td class="sub">' + esc(r.borrowDate) + '</td>'
          + '<td class="sub">' + esc(r.dueDate) + '</td>'
          + '<td class="sub">' + (r.returnDate || '-') + '</td>'
          + '<td>' + statusTag(r) + '</td>'
          + '<td>' + r.renewCount + '</td>'
          + '<td>' + fmt(r.fine) + '</td>'
          + '<td class="ops">'
          + (r.returnable ? '<button class="btn mini primary" data-act="return" data-id="' + esc(r.id) + '">还书</button>' : '')
          + (r.renewable ? '<button class="btn mini" data-act="renew" data-id="' + esc(r.id) + '">续借</button>' : '')
          + '</td></tr>';
      });
      box.innerHTML = html + '</tbody></table>';
    }).catch(function (e) { toast(e.message, true); });
}

document.getElementById('recordTable').addEventListener('click', function (ev) {
  var btn = ev.target.closest('button[data-act]');
  if (!btn) return;
  var id = btn.getAttribute('data-id');
  var act = btn.getAttribute('data-act');
  if (act === 'return') doReturn(id);
  if (act === 'renew') doRenew(id);
});

function doBorrow() {
  api('/api/borrow', { readerKey: val('borrowReader'), bookKey: val('borrowBook') })
    .then(function (r) {
      toast('借阅成功，应还日期 ' + r.dueDate);
      document.getElementById('borrowReader').value = '';
      document.getElementById('borrowBook').value = '';
      loadRecords();
      loadBooks();
      loadDashboard();
    }).catch(function (e) { toast(e.message, true); });
}

function doReturn(id) {
  api('/api/return', { recordId: id }).then(function (r) {
    toast(r.fine > 0 ? ('归还成功，应收罚金 ' + fmt(r.fine) + ' 元') : '归还成功');
    loadRecords();
    loadBooks();
    loadDashboard();
  }).catch(function (e) { toast(e.message, true); });
}

function doRenew(id) {
  api('/api/renew', { recordId: id }).then(function (r) {
    toast('续借成功，新的应还日期 ' + r.dueDate);
    loadRecords();
    loadDashboard();
  }).catch(function (e) { toast(e.message, true); });
}

/* ---------- 弹窗 ---------- */

function openModal() { document.getElementById('modal').classList.remove('hidden'); }
function closeModal() { document.getElementById('modal').classList.add('hidden'); }
document.getElementById('modal').addEventListener('click', function (ev) {
  if (ev.target.id === 'modal') closeModal();
});
document.addEventListener('keydown', function (ev) {
  if (ev.key === 'Escape') closeModal();
});

/* ---------- 元数据 ---------- */

function loadMeta() {
  api('/api/meta').then(function (m) {
    state.readerTypes = m.readerTypes || [];
    document.getElementById('metaInfo').textContent =
      '数据目录 ' + m.dataDir + ' · 今日 ' + m.today + ' · 共 ' + m.bookKinds + ' 种图书 / ' + m.readerCount + ' 位读者';
    document.getElementById('footVersion').textContent = 'v' + m.version;
    document.getElementById('footAuthor').textContent = m.author;
    var repo = document.getElementById('footRepo');
    repo.setAttribute('href', m.repoUrl);
    repo.textContent = m.repoUrl.replace('https://github.com/', 'github.com/');
    var select = document.getElementById('bookCategory');
    var current = select.value;
    var html = '<option value="">全部分类</option>';
    (m.categories || []).forEach(function (c) {
      html += '<option value="' + esc(c) + '">' + esc(c) + '</option>';
    });
    select.innerHTML = html;
    select.value = current;
  }).catch(function (e) { toast(e.message, true); });
}

/* ---------- 启动 ---------- */
loadMeta();
loadDashboard();
</script>
</body>
</html>
""";
}
