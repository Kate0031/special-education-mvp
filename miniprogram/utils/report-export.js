const { AI_NOTICE, TEMPLATE_NOTICE, TEACHING_NOTICE } = require('./privacy');

const APP_NAME = '特殊教育智能辅助干预系统';

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, char => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[char]);
}

function buildReportHtml(report, reportId) {
  const reportTitle = '教学分析报告';
  const sections = [
    ['行为变化与趋势', report.behaviorChanges],
    ['关注提醒', report.attentionConcerns],
    ['干预与训练建议', report.alternativeSuggestions]
  ];
  const notice = report.aiGenerated ? AI_NOTICE : TEMPLATE_NOTICE;
  const metadata = report.aiGenerated ? {
    AIGC: {
      Label: '1',
      ContentProducer: APP_NAME,
      ProduceID: reportId,
      ReservedCode1: '',
      ContentPropagator: APP_NAME,
      PropagateID: reportId,
      ReservedCode2: ''
    }
  } : {};
  const body = sections.filter(([, items]) => items && items.length).map(([label, items]) => {
    const entries = items.map(item => '<h3>' + escapeHtml(item.title || '') + '</h3><p>' +
      escapeHtml(item.content || '') + '</p>').join('');
    return '<section><h2>' + label + '</h2>' + entries + '</section>';
  }).join('');
  return '<!doctype html><html lang="zh-CN"><head><meta charset="utf-8">' +
    '<meta name="viewport" content="width=device-width, initial-scale=1">' +
    (report.aiGenerated ? '<meta name="AIGC" content="' + escapeHtml(JSON.stringify(metadata)) + '">' : '') +
    '<title>' + reportTitle + '</title><style>body{font:16px/1.7 system-ui,sans-serif;' +
    'max-width:780px;margin:2rem auto;padding:0 1rem;color:#1f2937}p{white-space:pre-wrap}' +
    'h3{margin-bottom:0}section{border-top:1px solid #ddd}</style></head><body>' +
    '<h1>' + reportTitle + '</h1><p><strong>' + notice + '</strong></p>' +
    body + '<footer><p>' + TEACHING_NOTICE + '</p></footer></body></html>';
}

module.exports = { buildReportHtml };
