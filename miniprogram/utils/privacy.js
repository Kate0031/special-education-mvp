const AI_NOTICE = '本内容由人工智能生成，仅供教学参考，需人工复核';
const TEMPLATE_NOTICE = '本内容由规则模板生成，仅供教学参考，需人工复核';
const TEACHING_NOTICE = '本系统为特殊教育教学支持工具，用于课堂行为观察记录、训练目标管理与周期评估辅助。系统中的智能分析结果由大语言模型基于已记录的行为数据生成，仅作为教师复核与干预设计的参考，不构成医学诊断、治疗建议、教育安置或鉴定结论。任何干预方案应由资源教师、家长及相关专业人员结合实际情况确定。使用本系统形成的记录与报告，不得作为医疗诊断或残疾评定的依据。';

function maskStudentName(name) {
  const first = Array.from((name || '').trim())[0];
  return first && first !== '*' ? first + '*' : '*';
}

module.exports = { AI_NOTICE, TEMPLATE_NOTICE, TEACHING_NOTICE, maskStudentName };
