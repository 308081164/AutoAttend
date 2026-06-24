<template>
  <div class="quote-project-page">
    <div class="page-head">
      <div class="head-links">
        <router-link to="/quote" class="head-link-inline">← 报价列表</router-link>
        <router-link to="/quote/config" class="head-link-inline">{{ $t('quote.quoteConfigNav') }}</router-link>
      </div>
      <h1>{{ pageTitle }}</h1>
      <p v-if="isNew && isSolutionMode" class="solution-hero-text">
        一次商务机会对应<strong>一套系统</strong>：若尚未规划交付物，可先走「解决方案向导」；在此页维护各交付物功能清单、统一计算与商务调价。代码仓库仅创建<strong>一个</strong>共用仓库。
      </p>
      <p v-else-if="isNew" class="solution-hero-text">
        结构化录入项目维度与<strong>功能模块 / 功能点</strong>，计算人天与对外报价；适合单栈或单交付场景。
      </p>
      <p v-else class="solution-hero-text solution-hero-text--muted">
        项目 #{{ quoteProjectIdForApi || '—' }} · {{ isSolutionMode ? '按交付物维护功能清单，保存后可在「报价计算」中生成基线价与对外价。' : '维护功能清单与报价计算偏好。' }}
      </p>
    </div>

    <div v-if="pageLoading" class="placeholder">{{ $t('quote.loading') }}</div>
    <template v-else>
      <div class="quote-project-layout">
        <div class="quote-project-main">
      <section class="card">
        <h2>项目基础</h2>
        <div class="grid">
          <label>{{ $t('quote.name') }} <input v-model="form.name" class="inp" /></label>
          <label>{{ $t('quote.projectType') }}
            <select v-model="form.projectType" class="inp">
              <option value="website">企业官网</option>
              <option value="ecommerce_miniprogram">电商小程序</option>
              <option value="admin">管理后台</option>
              <option value="app">APP</option>
              <option value="other">其他</option>
            </select>
          </label>
          <label>{{ $t('quote.techStack') }}
            <select v-model="form.techStack" class="inp">
              <option value="vue_node">Vue+Node</option>
              <option value="react_java">React+Java</option>
              <option value="miniprogram">小程序原生</option>
              <option value="flutter">Flutter</option>
              <option value="other">其他</option>
            </select>
          </label>
          <label>{{ $t('quote.designType') }}
            <select v-model="form.designType" class="inp">
              <option value="has_design">已有设计稿</option>
              <option value="need_design">需 UI 设计</option>
              <option value="template">套用模板</option>
            </select>
          </label>
          <label>{{ $t('quote.dataMigration') }}
            <select v-model="form.dataMigration" class="inp">
              <option value="none">无</option>
              <option value="migrate">需从旧系统迁移</option>
              <option value="third_party">需第三方接口对接</option>
            </select>
          </label>
          <label>{{ $t('quote.concurrency') }}
            <select v-model="form.concurrency" class="inp">
              <option value="lt100">&lt;100</option>
              <option value="r100_1000">100–1000</option>
              <option value="r1000_10000">1000–10000</option>
              <option value="gt10000">10000+</option>
            </select>
          </label>
          <label>{{ $t('quote.securityLevel') }}
            <select v-model="form.securityLevel" class="inp">
              <option value="normal">普通</option>
              <option value="financial">金融级</option>
              <option value="government">政府级</option>
            </select>
          </label>
          <label>{{ $t('quote.deployType') }}
            <select v-model="form.deployType" class="inp">
              <option value="single">单机</option>
              <option value="cloud">云服务器</option>
              <option value="k8s">容器化/K8s</option>
            </select>
          </label>
        </div>
        <label class="block">关联客户</label>
        <select
          class="inp inp--customer"
          :value="form.customerId != null ? String(form.customerId) : ''"
          @change="onCustomerLinkChange"
        >
          <option value="">不关联</option>
          <option v-for="c in customerOptions" :key="c.id" :value="String(c.id)">{{ c.name }}{{ c.company ? ' · ' + c.company : '' }}</option>
        </select>
        <label class="block">{{ $t('quote.prdSummary') }}</label>
        <textarea v-model="form.prdSummary" class="textarea" rows="4" placeholder="PRD 或需求摘要，有助于提高置信度"></textarea>
      </section>

      <section class="card">
        <h2>{{ $t('quote.quoteDocMetaTitle') }}</h2>
        <p class="hint quote-doc-meta-hint">{{ $t('quote.quoteDocMetaHint') }}</p>
        <div class="quote-subject-mode">
          <span class="mode-label">{{ $t('quote.quoteSubjectModeLabel') }}</span>
          <label class="mode-opt"><input v-model="form.quoteSubjectMode" type="radio" value="legal_entity" /> {{ $t('quote.quoteSubjectLegal') }}</label>
          <label class="mode-opt"><input v-model="form.quoteSubjectMode" type="radio" value="natural_person" /> {{ $t('quote.quoteSubjectNatural') }}</label>
          <label class="mode-opt"><input v-model="form.quoteSubjectMode" type="radio" value="manual" /> {{ $t('quote.quoteSubjectManual') }}</label>
        </div>
        <p v-if="quoteSubjectIncomplete" class="warn-banner">{{ $t('quote.quoteSubjectIncomplete') }}</p>
        <div v-if="form.quoteSubjectMode !== 'manual'" class="quote-header-preview">
          <div class="preview-title">{{ $t('quote.quoteHeaderPreview') }}</div>
          <p v-if="resolvedQuotePreview.vendorName"><strong>{{ $t('quote.quoteVendorName') }}：</strong>{{ resolvedQuotePreview.vendorName }}</p>
          <p v-if="resolvedQuotePreview.contactInfo"><strong>{{ $t('quote.quoteContactInfo') }}：</strong>{{ resolvedQuotePreview.contactInfo }}</p>
          <p v-if="!resolvedQuotePreview.vendorName && !resolvedQuotePreview.contactInfo" class="preview-empty">{{ $t('quote.quoteHeaderPreviewEmpty') }}</p>
        </div>
        <div v-else class="grid">
          <label class="full">{{ $t('quote.quoteVendorName') }} <input v-model="form.quoteVendorName" class="inp wide" :placeholder="$t('quote.quoteVendorNamePh')" /></label>
          <label class="full">{{ $t('quote.quoteContactInfo') }} <input v-model="form.quoteContactInfo" class="inp wide" :placeholder="$t('quote.quoteContactInfoPh')" /></label>
        </div>
        <div class="quote-doc-actions">
          <button type="button" class="btn secondary btn-sm-pad" @click="showPartyBModal = true">{{ $t('quote.editPartyBTemplate') }}</button>
          <router-link to="/quote/config" class="link-config">{{ $t('quote.openQuoteConfig') }}</router-link>
        </div>
        <label class="full block-label">{{ $t('quote.quoteValidityNote') }}</label>
        <div class="quote-validity-row">
          <input
            v-model.number="quoteValidityDays"
            type="number"
            min="1"
            step="1"
            class="inp quote-validity-days"
            :placeholder="$t('quote.quoteValidityDaysPh')"
          />
          <select v-model="quoteValidityDayKind" class="inp quote-validity-kind">
            <option value="natural">{{ $t('quote.quoteValidityNatural') }}</option>
            <option value="workday">{{ $t('quote.quoteValidityWorkday') }}</option>
          </select>
        </div>
        <p class="hint quote-validity-hint">{{ $t('quote.quoteValidityStructuredHint') }}</p>
        <p v-if="quoteValidityLegacyNote" class="warn-banner quote-validity-legacy">{{ $t('quote.quoteValidityLegacyHint') }}{{ quoteValidityLegacyNote }}</p>
      </section>

      <party-b-profile-edit-modal :visible="showPartyBModal" @close="showPartyBModal = false" @saved="onPartyBProfileSaved" />
      <div v-if="showSaveValidationModal" class="quote-modal-root" role="dialog" aria-modal="true" @click.self="showSaveValidationModal = false">
        <div class="quote-modal-card">
          <h3>{{ $t('quote.saveValidationTitle') }}</h3>
          <ul class="quote-validation-list">
            <li v-for="(line, i) in saveValidationErrors" :key="'ve-' + i">{{ line }}</li>
          </ul>
          <p class="hint">{{ $t('quote.saveValidationHint') }}</p>
          <button type="button" class="btn primary" @click="showSaveValidationModal = false">{{ $t('quote.saveValidationClose') }}</button>
        </div>
      </div>
      <div v-if="showPriceRegenModal" class="quote-modal-root" role="dialog" aria-modal="true" @click.self="closePriceRegenModal">
        <div class="quote-modal-card quote-modal-card--wide">
          <h3>{{ $t('quote.priceRegenModalTitle') }}</h3>
          <p class="hint">{{ $t('quote.priceRegenModalBody') }}</p>
          <ul class="quote-regen-task-list">
            <li v-for="t in requiredPriceRegenTasks" :key="t.key" :class="{ 'is-done': outputRegenAck[t.key] }">
              <span class="quote-regen-task-label">{{ t.label }}</span>
              <span v-if="outputRegenAck[t.key]" class="ok-tag">{{ $t('quote.priceRegenAcked') }}</span>
              <button v-else type="button" class="btn secondary btn-sm-pad" @click="runPriceRegenTask(t.key)">{{ $t('quote.priceRegenGoAction') }}</button>
            </li>
          </ul>
          <p class="hint">{{ $t('quote.priceRegenTip') }}</p>
          <div class="quote-modal-actions">
            <button type="button" class="btn secondary" @click="closePriceRegenModal">{{ $t('quote.priceRegenClose') }}</button>
          </div>
        </div>
      </div>
      <div v-if="showQuoteErrorGuideModal" class="quote-modal-root" role="dialog" aria-modal="true" @click.self="showQuoteErrorGuideModal = false">
        <div class="quote-modal-card">
          <h3>{{ quoteErrorGuideTitle }}</h3>
          <pre class="quote-error-pre">{{ quoteErrorGuideBody }}</pre>
          <p v-if="quoteErrorGuideHint" class="hint">{{ quoteErrorGuideHint }}</p>
          <button type="button" class="btn primary" @click="showQuoteErrorGuideModal = false">{{ $t('quote.saveValidationClose') }}</button>
        </div>
      </div>

      <section class="card solution-modules-card">
        <h2>{{ isSolutionMode ? '解决方案 · 功能清单' : '功能清单' }}</h2>
        <p v-if="!isSolutionMode" class="solution-scope-lead">
          按<strong>业务模块</strong>维护功能点（复杂度、数量）。需要 AI 辅助时，使用下方「AI 智能录入」。
        </p>
        <p v-else class="solution-scope-lead">
          各<strong>交付物</strong>下可有多条模块；同一交付物键下的模块会合并为报价单中的一组。需要调整交付物划分可使用<strong>解决方案向导</strong>预规划后再回到本页。
        </p>
        <div class="module-entry-mode-row" role="group" :aria-label="$t('quote.moduleEntryModeLabel')">
          <span class="module-mode-label">{{ $t('quote.moduleEntryModeLabel') }}</span>
          <label class="mode-opt-inline">
            <input v-model="moduleEntryMode" type="radio" value="manual" />
            {{ $t('quote.moduleEntryManual') }}
          </label>
          <label class="mode-opt-inline">
            <input v-model="moduleEntryMode" type="radio" value="ai" />
            {{ $t('quote.moduleEntryAi') }}
          </label>
          <label class="mode-opt-inline">
            <input v-model="moduleEntryMode" type="radio" value="agent" />
            Agent 智能引导
          </label>
        </div>

        <div v-show="moduleEntryMode === 'ai'" class="quote-ai-panel">
          <p v-if="isSolutionMode" class="hint" style="margin-bottom:8px">解决方案模式：AI 将按当前页面已确认的<strong>交付物键</strong>与<strong>各交付物技术栈</strong>填充模块与功能点。</p>
          <p class="hint">{{ $t('quote.aiModuleHint') }}</p>
          <label class="block">{{ $t('quote.aiModuleRequirementLabel') }}</label>
          <textarea v-model="aiRequirementText" class="textarea" rows="8" :placeholder="$t('quote.aiModulePlaceholder')"></textarea>
          <div class="ai-char-count" :class="{ warn: aiCharCount > 10000, over: aiCharCount > 100000 }">
            {{ aiCharCount.toLocaleString() }} / 100,000 字
            <span v-if="aiCharCount > 10000">（将分批解析）</span>
          </div>
          <div class="ai-file-row">
            <label class="btn secondary ai-file-btn" :class="{ disabled: aiFileExtracting }">
              {{ aiFileExtracting ? $t('quote.aiModuleUploadExtracting') : $t('quote.aiModuleUploadText') }}
              <input type="file" class="visually-hidden-file" accept=".txt,.md,.markdown,.pdf,.doc,.docx,text/plain,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document" :disabled="aiFileExtracting" @change="onAiRequirementFile" />
            </label>
            <span v-if="aiFileName" class="ai-file-name">{{ aiFileName }}</span>
          </div>
          <div class="ai-merge-row">
            <span class="ai-merge-label">{{ $t('quote.aiModuleMergeLabel') }}</span>
            <label class="mode-opt-inline">
              <input v-model="aiMergeMode" type="radio" value="replace" />
              {{ $t('quote.aiModuleMergeReplace') }}
            </label>
            <label class="mode-opt-inline">
              <input v-model="aiMergeMode" type="radio" value="append" />
              {{ $t('quote.aiModuleMergeAppend') }}
            </label>
          </div>
          <button type="button" class="btn primary" :disabled="aiModuleParsing" @click="runAiParseModules">
            {{ aiModuleParsing ? $t('quote.aiModuleParsing') : $t('quote.aiModuleParseBtn') }}
          </button>
          <p v-if="aiModuleMsg" :class="aiModuleOk ? 'ok' : 'err'" style="margin-top:10px">{{ aiModuleMsg }}</p>
        </div>

        <!-- Agent 智能引导面板 -->
        <div v-show="moduleEntryMode === 'agent'" class="quote-agent-panel">
          <p class="hint">通过 Agent 智能引导客户自助描述需求，AI 将整理为结构化文本后自动填充到上方输入框。</p>
          <p v-if="!quoteProjectIdForApi" class="hint err" style="margin-bottom:12px">
            请先点击页面底部「保存」创建报价项目，再使用 Agent 会话（新建页未保存时没有项目编号，无法创建会话）。
          </p>

          <!-- 当前活跃会话 -->
          <div v-if="activeAgentSession" class="agent-session-card">
            <div class="agent-session-header">
              <span class="agent-status" :class="activeAgentSession.status === 'active' ? 'agent-status--active' : 'agent-status--ended'">
                {{ activeAgentSession.status === 'active' ? '进行中' : '已结束' }}
              </span>
              <span class="agent-meta">消息 {{ activeAgentSession.totalMessages || 0 }} 条</span>
              <span class="agent-meta">Token {{ (activeAgentSession.totalInputTokens || 0) + (activeAgentSession.totalOutputTokens || 0) }}</span>
            </div>
            <div class="agent-share-row">
              <input class="inp" :value="buildAgentShareLink(activeAgentSession.publicToken)" readonly style="flex:1" />
              <button type="button" class="btn secondary" @click="copyAgentShareLink">{{ agentLinkCopied ? '已复制 ✓' : '复制链接' }}</button>
            </div>
            <div class="agent-actions">
              <button type="button" class="btn secondary" @click="openAgentChat(activeAgentSession.publicToken)">查看对话</button>
              <button v-if="activeAgentSession.status === 'active'" type="button" class="btn danger" @click="terminateAgentSession(activeAgentSession.id)">终止会话</button>
              <button v-if="activeAgentSession.status !== 'active' && activeAgentSession.summaryText" type="button" class="btn primary" @click="applyAgentSummary(activeAgentSession)">应用摘要到 AI 录入</button>
            </div>
          </div>

          <!-- 无活跃会话 -->
          <div v-else class="agent-empty">
            <p>暂无进行中的 Agent 会话</p>
            <button type="button" class="btn primary" :disabled="!quoteProjectIdForApi" @click="showCreateAgentModal = true">新建 Agent 会话</button>
          </div>

          <!-- 已结束的会话列表 -->
          <div v-if="endedAgentSessions.length" class="agent-ended-list">
            <h4 style="margin:16px 0 8px">已结束的会话</h4>
            <div v-for="s in endedAgentSessions" :key="'aes-' + s.id" class="agent-ended-item">
              <span>{{ formatDate(s.createdAt) }}</span>
              <span class="agent-meta">{{ s.totalMessages || 0 }} 条消息</span>
              <button type="button" class="btn secondary small" @click="viewHistorySession(s)">查看</button>
              <button v-if="s.summaryText" type="button" class="btn secondary small" @click="applyAgentSummary(s)">应用</button>
            </div>
          </div>
        </div>

        <!-- 创建 Agent 会话弹窗 -->
        <div v-if="showCreateAgentModal" class="modal-overlay" @click.self="showCreateAgentModal = false">
          <div class="modal-card modal-card--agent-create">
            <h3>新建 Agent 会话</h3>
            <p class="hint" style="margin-bottom:12px">可选：导入前期与客户的沟通记录或附件，让 Agent 提前了解需求背景。</p>
            <div class="form-group">
              <label>沟通记录文本（可选）</label>
              <textarea v-model="agentBgText" class="textarea" rows="4" placeholder="粘贴微信聊天记录、电话纪要等..."></textarea>
            </div>
            <div class="form-group">
              <label>已有附件（可选）</label>
              <p class="hint agent-bg-hint">
                上传本地文件作为 Agent 背景材料，AI 将在对话中参考这些内容（最多 12 个）。
              </p>
              <p v-if="agentBgAttachError" class="hint err" style="margin-top:6px">{{ agentBgAttachError }}</p>
              <div v-if="agentBgAttachLoading" class="hint" style="margin-top:8px">加载附件列表…</div>
              <template v-else>
                <div class="agent-bg-upload-row">
                  <input
                    ref="agentBgFileInput"
                    type="file"
                    style="display:none"
                    accept="image/*,.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt"
                    @change="onAgentBgFileSelected"
                  >
                  <button type="button" class="btn secondary small" :disabled="agentBgUploading" @click="$refs.agentBgFileInput && $refs.agentBgFileInput.click()">
                    {{ agentBgUploading ? '上传中…' : '上传文件' }}
                  </button>
                  <span class="hint agent-bg-upload-note">支持图片与常见文档；上传后立即加入下列列表并默认勾选。</span>
                </div>
                <div v-if="!agentBgAvailableAttachments.length" class="hint" style="margin-top:8px">暂无附件，请先上传。</div>
                <ul v-else class="agent-bg-att-list">
                  <li v-for="a in agentBgAvailableAttachments" :key="'abg-' + a.id" class="agent-bg-att-item">
                    <label class="agent-bg-att-label">
                      <input type="checkbox" :value="a.id" v-model="agentBgSelectedAttachmentIds">
                      <span class="agent-bg-att-name" :title="a.fileName">{{ a.fileName }}</span>
                      <span class="agent-bg-att-meta">{{ formatAgentBgSize(a.fileSize) }}</span>
                    </label>
                  </li>
                </ul>
              </template>
            </div>
            <div class="modal-actions">
              <button type="button" class="btn secondary" @click="showCreateAgentModal = false">取消</button>
              <button type="button" class="btn primary" :disabled="agentCreating" @click="createAgentSession">
                {{ agentCreating ? '创建中...' : '创建会话' }}
              </button>
            </div>
          </div>
        </div>

        <div
          v-for="(dg, gIdx) in deliverableGroups"
          :key="'dg-' + dg.key + '-' + gIdx"
          class="deliverable-group"
        >
          <div v-if="showDeliverableGroupMeta(dg)" class="deliverable-group__head">
            <div class="deliverable-group__title">
              <span class="deliverable-group__badge">{{ isSolutionMode ? ('交付物 ' + (gIdx + 1)) : '功能模块' }}</span>
              <span class="deliverable-group__key-label">{{ formatDeliverableHeadTitle(dg) }}</span>
            </div>
            <div class="deliverable-group__meta">
              <label class="deliverable-inline">键
                <input
                  class="inp narrow"
                  :value="dg.key"
                  placeholder="web / app / api"
                  title="同一键下的模块归为同一交付物"
                  @input="syncDeliverableKey(dg.key, $event.target.value)"
                >
              </label>
              <label class="deliverable-inline">显示名
                <input
                  class="inp"
                  :value="deliverableLabelForGroup(dg.key)"
                  placeholder="如：管理后台 Web"
                  @input="syncDeliverableLabel(dg.key, $event.target.value)"
                >
              </label>
              <label v-if="isSolutionMode" class="deliverable-inline">计价技术栈
                <select
                  class="inp"
                  :value="techStackForDeliverableGroup(dg.key)"
                  @change="syncTechStackForGroup(dg.key, $event.target.value)"
                >
                  <option value="vue_node">Vue+Node</option>
                  <option value="react_java">React+Java</option>
                  <option value="miniprogram">小程序原生</option>
                  <option value="flutter">Flutter</option>
                  <option value="other">其他</option>
                </select>
              </label>
              <button type="button" class="btn secondary btn-sm" @click="addModuleInGroup(gIdx)">在本交付物下加模块</button>
              <button
                v-if="isSolutionMode"
                type="button"
                class="btn-sm danger"
                :disabled="!canRemoveDeliverableGroup(gIdx)"
                @click="removeDeliverableGroup(gIdx)"
              >移除本交付物</button>
            </div>
          </div>

          <div
            v-for="(mod, localI) in dg.modules"
            :key="'m-' + dg.indices[localI]"
            class="module-block module-block--nested"
          >
            <div class="mod-head">
              <span class="module-block__tag">模块</span>
              <input v-model="mod.name" class="inp mod-name" placeholder="模块名称" />
              <select class="inp preset-select" @change="applyPresetToModule(dg.indices[localI], $event)">
                <option value="">{{ $t('quote.addFromPreset') }}</option>
                <option v-for="p in presetItems" :key="'ps-' + p.id" :value="p.id">{{ formatPresetOption(p) }}</option>
              </select>
              <button type="button" class="btn-sm" @click="addItem(dg.indices[localI])">{{ $t('quote.addItem') }}</button>
              <button type="button" class="btn-sm danger" @click="removeModule(dg.indices[localI])">删模块</button>
            </div>
            <div class="item-table-head" role="row">
              <div class="item-col item-col-name th th-with-hint">
                <span class="th-label-text">{{ $t('quote.itemName') }}</span>
                <button
                  type="button"
                  class="th-hint-icon"
                  :aria-expanded="isTableHintOpen(dg.indices[localI], 'itemName') ? 'true' : 'false'"
                  :aria-controls="'quote-th-hint-itemName-' + dg.indices[localI]"
                  :aria-label="$t('quote.tableHeaderHintAria')"
                  @click.stop="toggleTableHint(dg.indices[localI], 'itemName')"
                >?</button>
                <div
                  v-show="isTableHintOpen(dg.indices[localI], 'itemName')"
                  :id="'quote-th-hint-itemName-' + dg.indices[localI]"
                  class="th-hint-popover"
                  role="tooltip"
                >{{ $t('quote.itemNameHint') }}</div>
              </div>
              <div class="item-col item-col-complexity th th-with-hint">
                <span class="th-label-text">{{ $t('quote.complexity') }}</span>
                <button
                  type="button"
                  class="th-hint-icon"
                  :aria-expanded="isTableHintOpen(dg.indices[localI], 'complexity') ? 'true' : 'false'"
                  :aria-controls="'quote-th-hint-complexity-' + dg.indices[localI]"
                  :aria-label="$t('quote.tableHeaderHintAria')"
                  @click.stop="toggleTableHint(dg.indices[localI], 'complexity')"
                >?</button>
                <div
                  v-show="isTableHintOpen(dg.indices[localI], 'complexity')"
                  :id="'quote-th-hint-complexity-' + dg.indices[localI]"
                  class="th-hint-popover"
                  role="tooltip"
                >{{ $t('quote.complexityHint') }}</div>
              </div>
              <div class="item-col item-col-qty th th-with-hint">
                <span class="th-label-text">{{ $t('quote.quantity') }}</span>
                <button
                  type="button"
                  class="th-hint-icon"
                  :aria-expanded="isTableHintOpen(dg.indices[localI], 'quantity') ? 'true' : 'false'"
                  :aria-controls="'quote-th-hint-quantity-' + dg.indices[localI]"
                  :aria-label="$t('quote.tableHeaderHintAria')"
                  @click.stop="toggleTableHint(dg.indices[localI], 'quantity')"
                >?</button>
                <div
                  v-show="isTableHintOpen(dg.indices[localI], 'quantity')"
                  :id="'quote-th-hint-quantity-' + dg.indices[localI]"
                  class="th-hint-popover"
                  role="tooltip"
                >{{ $t('quote.quantityHint') }}</div>
              </div>
              <div class="item-col item-col-excl th" title="第三方固定成本等不参与商务等比例调价">不调价</div>
              <div class="item-col item-col-lineamt th">金额</div>
              <div class="item-col item-col-actions th" aria-hidden="true"></div>
            </div>
            <div v-for="(it, ii) in mod.items" :key="'i-' + dg.indices[localI] + '-' + ii" class="item-row">
              <input v-model="it.name" class="inp item-col-name" :placeholder="$t('quote.itemName')" />
              <select v-model="it.complexity" class="inp narrow item-col-complexity">
                <option value="simple">简单</option>
                <option value="standard">标准</option>
                <option value="medium">中等</option>
                <option value="complex">复杂</option>
                <option value="extreme">极复杂</option>
              </select>
              <input v-model.number="it.quantity" type="number" min="1" class="inp qty item-col-qty" />
              <label class="item-col item-col-excl chk-inline">
                <input type="checkbox" v-model="it.excludedFromScale" />
              </label>
              <div class="item-col item-col-lineamt hint">
                {{ formatLineAmt(it) }}
              </div>
              <div class="item-col-actions">
                <button type="button" class="btn-sm danger" @click="removeItem(dg.indices[localI], ii)">×</button>
              </div>
            </div>
          </div>

          <div v-if="showDeliverableSubtotal()" class="deliverable-group__subtotal">
            <span>本交付物金额小计（对外）：<strong>{{ deliverableSubtotalFmt(dg.key) }}</strong></span>
            <span class="hint" style="margin-left:8px">计算报价后按行金额汇总；未计算时显示 —</span>
          </div>
        </div>

        <div class="deliverable-global-actions">
          <button v-if="isSolutionMode" type="button" class="btn secondary" @click="goSolutionWizard">打开解决方案向导（规划交付物）</button>
          <button v-if="isSolutionMode" type="button" class="btn primary" @click="addDeliverableGroup">＋ 添加交付物</button>
          <button v-if="!isSolutionMode" type="button" class="btn secondary" @click="addModuleToDefaultDeliverable">添加模块</button>
        </div>
      </section>

      <section v-if="projectId" class="card quote-calc-card">
        <h2>报价计算</h2>
        <div class="risk-grid">
          <label v-for="r in riskConfigsForCalculator" :key="r.riskKey" class="chk">
            <input type="checkbox" :value="r.riskKey" v-model="selectedRisks" />
            {{ r.label }} ({{ formatRiskPct(r.defaultPct) }})
          </label>
          <label v-if="urgencyRiskMeta && urgencyRiskMeta.enabled" class="chk">
            <input type="checkbox" v-model="urgencyRush" />
            {{ urgencyRiskMeta.label }} ({{ formatRiskPct(urgencyRiskMeta.defaultPct) }})
          </label>
        </div>
        <label>{{ $t('quote.priceTier') }}
          <select v-model.number="priceConfigId" class="inp">
            <option v-for="p in priceConfigs" :key="p.id" :value="p.id">{{ formatPriceTierOption(p) }}</option>
          </select>
        </label>
        <label class="duration-coeff-row">{{ $t('quote.durationCoefficientOverride') }}
          <input v-model.number="durationCoefficientOverride" type="number" step="0.01" min="0.01" max="100" class="inp num narrow" :title="$t('quote.durationCoefficientHint')" @input="durationCoeffTouched = true" />
          <span class="hint">{{ $t('quote.durationCoefficientOverrideHint') }}</span>
        </label>
        <h3>{{ $t('quote.auditTitle') }}</h3>
        <div class="risk-grid">
          <label class="chk"><input type="checkbox" v-model="audit.changeLimit" /> 限制需求变更次数</label>
          <label class="chk"><input type="checkbox" v-model="audit.acceptanceClear" /> 验收标准明确</label>
          <label class="chk"><input type="checkbox" v-model="audit.paymentNodes" /> 付款节点约定</label>
          <label class="chk"><input type="checkbox" v-model="audit.deployFee" /> 含部署上线费用</label>
          <label class="chk"><input type="checkbox" v-model="audit.maintenanceScope" /> 维护期及范围明确</label>
        </div>
        <div class="quote-calc-actions">
          <button type="button" class="btn primary" :disabled="calculating || priceAdjusting" @click="runCalculate">
            <span v-if="calculating" class="quote-calc-inline-spinner" aria-hidden="true"></span>
            {{ calculating ? $t('quote.calculating') : $t('quote.calculate') }}
          </button>
        </div>

        <div v-if="calculating || priceAdjusting" class="quote-calc-loading-panel" role="status" aria-live="polite">
          <div class="quote-calc-spinner"></div>
          <p class="hint">{{ calculating ? $t('quote.calculatingHint') : $t('quote.priceAdjustingHint') }}</p>
        </div>

        <div
          v-if="calcResult && !calculating"
          ref="calcResultBox"
          class="result-box"
          :key="'calc-result-' + calcResult.id + '-' + calcResult.finalAmount + '-' + (calcResult.adjustedFinalAmount || '')"
        >
          <h3>{{ $t('quote.resultTitle') }}</h3>
          <p>{{ $t('quote.totalDays') }}：{{ calcResult.totalDays }} &nbsp; {{ $t('quote.durationCoefficientUsed') }}：{{ formatCoeff(calcResult.durationCoefficientUsed) }} &nbsp; {{ $t('quote.estimatedDuration') }}：{{ calcResult.estimatedDurationDays != null ? calcResult.estimatedDurationDays : '—' }} {{ $t('quote.durationUnitDays') }} &nbsp; {{ $t('quote.baseAmount') }}：¥{{ calcResult.baseAmount }}</p>
          <div class="duration-edit-row">
            <label>{{ $t('quote.customEstimatedDuration') }}
              <input v-model.number="customEstimatedDurationDays" type="number" min="0.01" max="99999" step="0.5" class="inp num narrow" />
              <span class="hint">{{ $t('quote.durationUnitDays') }}</span>
            </label>
            <button type="button" class="btn secondary btn-sm" :disabled="durationSaving || !calcResult.id" @click="saveCustomDuration">
              <span v-if="durationSaving" class="quote-calc-inline-spinner" aria-hidden="true"></span>
              {{ durationSaving ? $t('quote.durationSaving') : $t('quote.applyDuration') }}
            </button>
          </div>
          <p>{{ $t('quote.riskPct') }}：{{ calcResult.riskPctTotal }} &nbsp; 风险金额：¥{{ calcResult.riskAmount }}</p>
          <p>模型基线总价：¥{{ calcResult.baselineFinalAmount != null ? calcResult.baselineFinalAmount : calcResult.finalAmount }}
            <template v-if="calcResult.priceScaleFactor != null && Number(calcResult.priceScaleFactor) !== 1"> &nbsp; 商务系数：{{ calcResult.priceScaleFactor }}</template>
          </p>
          <p>{{ $t('quote.finalAmount') }}（对外）：<strong>¥{{ calcResult.finalAmount }}</strong></p>
          <p v-if="calcResult.priceAdjustNote" class="hint">调价说明：{{ calcResult.priceAdjustNote }}</p>
          <div class="price-adjust-row">
            <label>目标总价 ¥<input v-model.number="priceAdjustTarget" type="number" min="0" step="100" class="inp num narrow" placeholder="可选" /></label>
            <label>或 系数 <input v-model.number="priceAdjustFactor" type="number" min="0.01" max="100" step="0.01" class="inp num narrow" placeholder="如0.92" /></label>
            <label>说明 <input v-model="priceAdjustNote" class="inp" placeholder="可选，如客户预算区间" /></label>
            <button type="button" class="btn secondary" :disabled="priceAdjusting || calculating" @click="runPriceAdjust">
              <span v-if="priceAdjusting" class="quote-calc-inline-spinner" aria-hidden="true"></span>
              {{ priceAdjusting ? $t('quote.priceAdjusting') : $t('quote.applyPriceAdjust') }}
            </button>
          </div>
          <p>{{ $t('quote.confidence') }}：{{ calcResult.confidenceScore }}（{{ calcResult.confidenceLevel }}）</p>
          <ul v-if="calcResult.riskHints && calcResult.riskHints.length"><li v-for="(h, i) in calcResult.riskHints" :key="i">{{ h }}</li></ul>
          <p class="hint">{{ $t('quote.quoteExportInSidebarHint') }}</p>
        </div>
      </section>

      <section v-if="projectId" class="card contract-supplement-card">
        <h2>{{ $t('quote.contractSupplementTitle') }}</h2>
        <p class="hint">{{ $t('quote.contractSupplementHint') }}</p>
        <p class="hint autosave-hint">{{ $t('quote.contractSupplementAutoSaveHint') }}</p>

        <h3 class="subh">{{ $t('quote.paymentPlanTitle') }}</h3>
        <div class="table-wrap">
          <table class="data-table compact-contract">
            <thead>
              <tr>
                <th>{{ $t('quote.paymentPhaseName') }}</th>
                <th>{{ $t('quote.paymentPercent') }}</th>
                <th>{{ $t('quote.paymentTrigger') }}</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, pi) in contractContext.paymentPlan" :key="'pp-' + pi">
                <td><input v-model="row.phaseName" class="inp" /></td>
                <td><input v-model.number="row.percent" type="number" min="0" max="100" step="1" class="inp num narrow" /></td>
                <td><input v-model="row.triggerNote" class="inp wide" /></td>
                <td><button type="button" class="btn-sm danger" @click="removePaymentPhase(pi)">×</button></td>
              </tr>
            </tbody>
          </table>
        </div>
        <button type="button" class="btn secondary btn-sm" @click="addPaymentPhase">{{ $t('quote.addPaymentPhase') }}</button>

        <div class="grid contract-grid-2">
          <label>{{ $t('quote.taxInvoiceNote') }}
            <select v-model="contractContext.taxInvoicePreset" class="inp">
              <option v-for="opt in taxInvoiceOptions" :key="opt.v" :value="opt.v">{{ opt.l }}</option>
            </select>
          </label>
          <label>{{ $t('quote.warrantyMonths') }} <input v-model.number="contractContext.warrantyMonths" type="number" min="0" max="120" class="inp num" /></label>
          <label v-if="contractContext.taxInvoicePreset === 'other'" class="block-full">{{ $t('quote.taxInvoiceCustom') }}
            <input v-model="contractContext.taxInvoiceCustom" class="inp" :placeholder="$t('quote.taxInvoiceCustomPh')" />
          </label>
        </div>

        <div class="sla-block block-full">
          <div class="sla-label-row">
            <span class="sla-label-text">{{ $t('quote.maintenanceSlaNote') }}</span>
            <button
              type="button"
              class="th-hint-icon"
              :aria-expanded="slaHintOpen ? 'true' : 'false'"
              :aria-controls="'quote-sla-hint'"
              :aria-label="$t('quote.slaHintAria')"
              @click.stop="slaHintOpen = !slaHintOpen"
            >?</button>
            <div
              v-show="slaHintOpen"
              id="quote-sla-hint"
              class="th-hint-popover sla-hint-popover"
              role="tooltip"
            >{{ $t('quote.slaHintText') }}</div>
          </div>
          <div class="risk-grid sla-check-grid">
            <label v-for="opt in slaPresetOptions" :key="opt.k" class="chk">
              <input type="checkbox" :checked="contractContext.maintenanceSlaKeys.includes(opt.k)" @change="toggleSlaKey(opt.k, $event)" />
              {{ opt.l }}
            </label>
          </div>
          <label class="block sla-extra-label">{{ $t('quote.slaExtraNote') }}</label>
          <input v-model="contractContext.maintenanceSlaExtra" class="inp block-inp" :placeholder="$t('quote.slaExtraPlaceholder')" />
        </div>

        <h3 class="subh">{{ $t('quote.deliverablesTitle') }}</h3>
        <div class="risk-grid">
          <label v-for="opt in deliverableOptions" :key="opt.k" class="chk">
            <input type="checkbox" :checked="contractContext.deliverables.includes(opt.k)" @change="toggleDeliverable(opt.k, $event)" />
            {{ opt.l }}
          </label>
        </div>

        <h3 class="subh">{{ $t('quote.acceptanceTitle') }}</h3>
        <div class="grid contract-grid-2">
          <label>{{ $t('quote.acceptanceObjectionDays') }} <input v-model.number="contractContext.acceptanceObjectionDays" type="number" min="0" max="60" class="inp num" /></label>
        </div>
        <label class="block">{{ $t('quote.acceptanceCriteriaNote') }}</label>
        <textarea v-model="contractContext.acceptanceCriteriaNote" class="textarea" rows="3" :placeholder="$t('quote.acceptanceCriteriaPlaceholder')"></textarea>

        <h4 class="subh acceptance-tc-subh">{{ $t('quote.acceptanceTestCasesTitle') }}</h4>
        <p class="hint">{{ $t('quote.acceptanceTestCasesHint') }}</p>
        <div class="btn-row export-row acceptance-tc-toolbar">
          <button type="button" class="btn primary" :disabled="aiAcceptanceParsing" @click="runAiAcceptanceTestCases">
            {{ aiAcceptanceParsing ? $t('quote.aiAcceptanceParsing') : $t('quote.aiAcceptanceBtn') }}
          </button>
          <span class="ai-merge-label">{{ $t('quote.aiAcceptanceMergeLabel') }}</span>
          <label class="chk"><input type="radio" v-model="aiAcceptanceMergeMode" value="replace" /> {{ $t('quote.aiAcceptanceMergeReplace') }}</label>
          <label class="chk"><input type="radio" v-model="aiAcceptanceMergeMode" value="append" /> {{ $t('quote.aiAcceptanceMergeAppend') }}</label>
          <button type="button" class="btn secondary btn-sm" @click="addAcceptanceTestCase">{{ $t('quote.addAcceptanceTestCase') }}</button>
        </div>
        <p v-if="aiAcceptanceMsg" :class="aiAcceptanceOk ? 'ok' : 'err'">{{ aiAcceptanceMsg }}</p>
        <div class="table-wrap acceptance-tc-wrap">
          <table class="data-table compact-contract acceptance-tc-table">
            <thead>
              <tr>
                <th class="atc-th">{{ $t('quote.tcCaseName') }}</th>
                <th class="atc-th">{{ $t('quote.tcModule') }}</th>
                <th class="atc-th atc-th-narrow">{{ $t('quote.tcPriority') }}</th>
                <th class="atc-th">{{ $t('quote.tcPreconditions') }}</th>
                <th class="atc-th">{{ $t('quote.tcTestRole') }}</th>
                <th class="atc-th">{{ $t('quote.tcSteps') }}</th>
                <th class="atc-th">{{ $t('quote.tcExpected') }}</th>
                <th class="atc-th atc-th-narrow">{{ $t('quote.tcResult') }}</th>
                <th class="atc-th">{{ $t('quote.tcRemark') }}</th>
                <th class="atc-th atc-th-action"></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(trow, ti) in contractContext.acceptanceTestCases" :key="'atc-' + ti" class="acceptance-tc-tr">
                <td class="atc-td">
                  <input v-model="trow.caseName" class="atc-cell-input" :title="trow.caseName" :placeholder="$t('quote.tcCaseNamePh')" />
                </td>
                <td class="atc-td">
                  <select v-model="trow.module" class="atc-select" :title="trow.module">
                    <option value="">{{ $t('quote.tcModulePh') }}</option>
                    <option v-for="mn in quoteModuleNameOptions" :key="'mn-' + mn" :value="mn">{{ mn }}</option>
                  </select>
                </td>
                <td class="atc-td atc-td-narrow">
                  <select v-model="trow.priority" class="atc-select">
                    <option value="高">{{ $t('quote.tcPriorityHigh') }}</option>
                    <option value="中">{{ $t('quote.tcPriorityMed') }}</option>
                    <option value="低">{{ $t('quote.tcPriorityLow') }}</option>
                  </select>
                </td>
                <td class="atc-td">
                  <input v-model="trow.preconditions" class="atc-cell-input" :title="trow.preconditions" :placeholder="$t('quote.tcPreconditionsPh')" />
                </td>
                <td class="atc-td">
                  <input v-model="trow.testRole" class="atc-cell-input" :title="trow.testRole" :placeholder="$t('quote.tcTestRolePh')" />
                </td>
                <td class="atc-td">
                  <input v-model="trow.steps" class="atc-cell-input" :title="trow.steps" :placeholder="$t('quote.tcStepsPh')" />
                </td>
                <td class="atc-td">
                  <input v-model="trow.expectedResult" class="atc-cell-input" :title="trow.expectedResult" :placeholder="$t('quote.tcExpectedPh')" />
                </td>
                <td class="atc-td atc-td-narrow">
                  <select v-model="trow.testResult" class="atc-select">
                    <option value="待测试">{{ $t('quote.tcResultPending') }}</option>
                    <option value="通过">{{ $t('quote.tcResultPass') }}</option>
                    <option value="驳回">{{ $t('quote.tcResultReject') }}</option>
                  </select>
                </td>
                <td class="atc-td">
                  <input v-model="trow.remark" class="atc-cell-input" :title="trow.remark" />
                </td>
                <td class="atc-td atc-td-action"><button type="button" class="btn-sm danger" @click="removeAcceptanceTestCase(ti)">×</button></td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-if="!contractContext.acceptanceTestCases.length" class="hint">{{ $t('quote.acceptanceTestCasesEmpty') }}</p>

        <h3 class="subh">{{ $t('quote.milestonesTitle') }}</h3>
        <div class="table-wrap">
          <table class="data-table compact-contract">
            <thead>
              <tr>
                <th>{{ $t('quote.milestoneName') }}</th>
                <th>{{ $t('quote.milestoneOffsetDays') }}</th>
                <th>{{ $t('quote.milestoneNote') }}</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, mi) in contractContext.milestones" :key="'ms-' + mi">
                <td><input v-model="row.name" class="inp" /></td>
                <td><input v-model.number="row.offsetDays" type="number" min="0" class="inp num narrow" /></td>
                <td><input v-model="row.note" class="inp wide" /></td>
                <td><button type="button" class="btn-sm danger" @click="removeMilestone(mi)">×</button></td>
              </tr>
            </tbody>
          </table>
        </div>
        <button type="button" class="btn secondary btn-sm" @click="addMilestone">{{ $t('quote.addMilestone') }}</button>

        <label class="block">{{ $t('quote.disputeResolutionNote') }}</label>
        <input v-model="contractContext.disputeResolutionNote" class="inp block-inp" :placeholder="$t('quote.disputePlaceholder')" />

        <h3 class="subh">{{ $t('quote.contractAttachmentsTitle') }}</h3>
        <p class="hint">{{ $t('quote.contractAttachmentsHint') }}</p>
        <p class="hint">{{ $t('quote.contractAttachmentsInSidebarHint') }}</p>
        <p class="hint">{{ $t('quote.contractSupplementSaveHint') }}</p>
      </section>

      <section v-if="calcResult && calcResult.id" class="card">
        <h2>{{ $t('quote.contractTitle') }}</h2>
        <div class="grid">
          <label>{{ $t('quote.clientName') }} <input v-model="contract.clientName" class="inp" /></label>
          <label>
            {{ $t('quote.companyName') }}
            <input :value="contract.companyName" class="inp" readonly />
          </label>
          <label>{{ $t('quote.templateType') }}
            <select v-model="contract.templateType" class="inp">
              <option value="software_dev">软件开发合同</option>
              <option value="maintenance">维护服务合同</option>
            </select>
          </label>
        </div>
        <p class="hint">{{ $t('quote.contractBodyInSidebarHint') }}</p>
        <label class="block">合同正文（可编辑）</label>
        <textarea v-model="contract.editedContent" class="textarea contract-ta" rows="16"></textarea>
        <p v-if="contractMsg" :class="contractOk ? 'ok' : 'err'">{{ contractMsg }}</p>
      </section>
        </div>

        <aside v-if="projectId" class="quote-output-sidebar" :class="{ collapsed: outputSidebarCollapsed, 'price-stale': priceOutputsNeedRefreshHighlight }">
          <button
            type="button"
            class="sidebar-edge-toggle"
            :title="outputSidebarCollapsed ? $t('quote.outputSidebarExpand') : $t('quote.outputSidebarCollapse')"
            @click="toggleOutputSidebar"
          >{{ outputSidebarCollapsed ? '◀' : '▶' }}</button>
          <div v-show="!outputSidebarCollapsed" class="quote-output-sidebar-body">
            <h3 class="output-sidebar-title">{{ $t('quote.outputSidebarTitle') }}</h3>
            <p class="hint output-sidebar-hint">{{ $t('quote.outputSidebarHint') }}</p>

            <div v-if="calcResult && calcResult.id" class="output-sidebar-section">
              <h4 class="output-sidebar-subtitle">{{ $t('quote.outputSectionQuote') }}</h4>
              <div
                class="output-file-row"
                :class="{ 'is-ready': artifactReady.quoteHtml || artifactReady.quotePdf || artifactReady.quoteDocx }"
              >
                <span class="output-file-label">{{ $t('quote.outputSectionQuote') }} 导出（HTML/PDF/Word）</span>
                <div class="output-file-actions">
                  <select class="output-file-type-select" v-model="quoteDocType" :disabled="!calcResult">
                    <option value="quoteHtml">{{ $t('quote.outputQuoteHtml') }}</option>
                    <option value="quotePdf">{{ $t('quote.outputQuotePdf') }}</option>
                    <option value="quoteDocx">{{ $t('quote.outputQuoteDocx') }}</option>
                  </select>
                  <button
                    v-if="quotePreviewable"
                    type="button"
                    class="btn-tiny secondary"
                    :disabled="!calcResult"
                    @click="previewSelectedQuoteDoc"
                  >{{ $t('quote.outputPreview') }}</button>
                  <button
                    type="button"
                    class="btn-tiny primary"
                    :disabled="!calcResult"
                    @click="downloadSelectedQuoteDoc"
                  >{{ $t('quote.outputDownload') }}</button>
                </div>
              </div>
            </div>

            <div class="output-sidebar-section" :class="{ 'is-collapsed': sidebarCollapsedSections.attachments }">
              <h4 class="output-sidebar-subtitle collapsible" @click="sidebarCollapsedSections.attachments = !sidebarCollapsedSections.attachments">
                <span class="collapse-arrow" :class="{ rotated: !sidebarCollapsedSections.attachments }">▸</span>
                {{ $t('quote.outputSectionAttachments') }}
              </h4>
              <div v-show="!sidebarCollapsedSections.attachments" class="collapsible-body">
              <div class="output-file-row" :class="{ 'is-ready': artifactReady.attFunction }">
                <span class="output-file-label">{{ $t('quote.attachmentFunctionList') }}</span>
                <div class="output-file-actions">
                  <select class="output-file-type-select" v-model="attFunctionDocType" :disabled="!projectId">
                    <option value="html">{{ $t('quote.outputAttachmentHtml') }}</option>
                    <option value="pdf">{{ $t('quote.outputAttachmentPdf') }}</option>
                    <option value="docx">{{ $t('quote.outputAttachmentWord') }}</option>
                  </select>
                  <button type="button" class="btn-tiny secondary" :disabled="!projectId" @click="previewSelectedAttachmentFunctionDoc">{{ $t('quote.outputPreview') }}</button>
                  <button type="button" class="btn-tiny primary" :disabled="!projectId" @click="downloadSelectedAttachmentFunctionDoc">{{ $t('quote.outputDownload') }}</button>
                </div>
              </div>
              <div class="output-file-row" :class="{ 'is-ready': artifactReady.attAcceptance }">
                <span class="output-file-label">{{ $t('quote.attachmentAcceptance') }}</span>
                <div class="output-file-actions">
                  <select class="output-file-type-select" v-model="attAcceptanceDocType" :disabled="!projectId">
                    <option value="html">{{ $t('quote.outputAttachmentHtml') }}</option>
                    <option value="pdf">{{ $t('quote.outputAttachmentPdf') }}</option>
                    <option value="docx">{{ $t('quote.outputAttachmentWord') }}</option>
                  </select>
                  <button type="button" class="btn-tiny secondary" :disabled="!projectId" @click="previewSelectedAttachmentAcceptanceDoc">{{ $t('quote.outputPreview') }}</button>
                  <button type="button" class="btn-tiny primary" :disabled="!projectId" @click="downloadSelectedAttachmentAcceptanceDoc">{{ $t('quote.outputDownload') }}</button>
                </div>
              </div>
              <div class="output-file-row" :class="{ 'is-ready': artifactReady.attMilestones }">
                <span class="output-file-label">{{ $t('quote.attachmentMilestones') }}</span>
                <div class="output-file-actions">
                  <select class="output-file-type-select" v-model="attMilestonesDocType" :disabled="!projectId">
                    <option value="html">{{ $t('quote.outputAttachmentHtml') }}</option>
                    <option value="pdf">{{ $t('quote.outputAttachmentPdf') }}</option>
                    <option value="docx">{{ $t('quote.outputAttachmentWord') }}</option>
                  </select>
                  <button type="button" class="btn-tiny secondary" :disabled="!projectId" @click="previewSelectedAttachmentMilestonesDoc">{{ $t('quote.outputPreview') }}</button>
                  <button type="button" class="btn-tiny primary" :disabled="!projectId" @click="downloadSelectedAttachmentMilestonesDoc">{{ $t('quote.outputDownload') }}</button>
                </div>
              </div>
              </div>
            </div>

            <div v-if="calcResult && calcResult.id" class="output-sidebar-section" :class="{ 'is-collapsed': sidebarCollapsedSections.contract }">
              <h4 class="output-sidebar-subtitle collapsible" @click="sidebarCollapsedSections.contract = !sidebarCollapsedSections.contract">
                <span class="collapse-arrow" :class="{ rotated: !sidebarCollapsedSections.contract }">▸</span>
                {{ $t('quote.outputSectionContract') }}
              </h4>
              <div v-show="!sidebarCollapsedSections.contract" class="collapsible-body">
              <div class="output-file-row output-file-row--full" :class="{ 'is-ready': artifactReady.contractAi }">
                <span class="output-file-label">{{ $t('quote.genContract') }}</span>
                <button type="button" class="btn-tiny primary" :disabled="contractGenLoading" @click="runGenContract">{{ contractGenLoading ? '…' : $t('quote.outputRun') }}</button>
              </div>
              <div class="output-file-row output-file-row--full" :class="{ 'is-ready': artifactReady.contractBodySaved }">
                <span class="output-file-label">{{ $t('quote.saveContract') }}</span>
                <button type="button" class="btn-tiny secondary" @click="saveContractBody">{{ $t('quote.outputRun') }}</button>
              </div>
              <div
                class="output-file-row output-file-row--full"
                :class="{ 'is-ready': artifactReady.contractHtml || artifactReady.contractPdf || artifactReady.contractDocx }"
              >
                <span class="output-file-label">
                  {{ $t('quote.outputSectionContract') }} 导出（HTML/PDF/Word）
                </span>
                <div class="output-file-actions">
                  <select class="output-file-type-select" v-model="contractDocType">
                    <option value="contractHtml">{{ $t('quote.exportContract') }}</option>
                    <option value="contractPdf">{{ $t('quote.exportContractPdf') }}</option>
                    <option value="contractDocx">{{ $t('quote.exportContractWord') }}</option>
                  </select>
                  <button
                    v-if="contractPreviewable"
                    type="button"
                    class="btn-tiny secondary"
                    @click="previewSelectedContractDoc"
                  >{{ $t('quote.outputPreview') }}</button>
                  <button
                    type="button"
                    class="btn-tiny primary"
                    @click="downloadSelectedContractDoc"
                  >{{ $t('quote.outputDownload') }}</button>
                </div>
              </div>
              </div>
            </div>

            <div class="output-sidebar-section output-sidebar-section--provision" :class="{ 'is-collapsed': sidebarCollapsedSections.repo }">
              <h4 class="output-sidebar-subtitle collapsible" @click="sidebarCollapsedSections.repo = !sidebarCollapsedSections.repo">
                <span class="collapse-arrow" :class="{ rotated: !sidebarCollapsedSections.repo }">▸</span>
                {{ $t('quote.outputSectionRepo') }}
              </h4>
              <div v-show="!sidebarCollapsedSections.repo" class="collapsible-body">
              <p v-if="isSolutionMode" class="hint sidebar-provision-hint">解决方案级报价仍只创建<strong>一个</strong> GitHub 仓库，多端可在同一仓库分目录管理。</p>
              <p class="hint sidebar-provision-hint">{{ $t('quote.outputRepoHint') }}</p>
              <div v-if="provisionMeta.repoFullName" class="provision-meta sidebar-provision-meta">
                <p><strong>{{ $t('quote.outputRepoLink') }}</strong><a :href="provisionMeta.repoHtmlUrl" target="_blank" rel="noopener">{{ provisionMeta.repoFullName }}</a></p>
                <p><strong>{{ $t('quote.outputRepoStatus') }}</strong>{{ provisionMeta.provisionStatus || '—' }} <span v-if="provisionMeta.provisionLastError" class="err">（{{ provisionMeta.provisionLastError }}）</span></p>
                <p><strong>{{ $t('quote.outputRepoCollab') }}</strong>{{ provisionMeta.provisionSyncedToCollab ? $t('quote.outputRepoCollabYes') : $t('quote.outputRepoCollabNo') }} <span v-if="provisionMeta.provisionSyncedAt">（{{ provisionMeta.provisionSyncedAt }}）</span></p>
              </div>
              <button
                v-if="provisionMeta.repoFullName && cloneCommandText"
                type="button"
                class="btn primary btn-block-sidebar"
                @click="copyCloneCommand"
              >
                {{ provisionCloneCopied ? $t('quote.outputCopyCloneDone') : $t('quote.outputCopyClone') }}
              </button>
              <button
                v-else
                type="button"
                class="btn primary btn-block-sidebar"
                :disabled="provisioning"
                @click="openProvisionModal"
              >
                {{ provisioning ? $t('quote.outputRepoProvisioning') : $t('quote.outputRepoOpen') }}
              </button>
              <p v-if="provisionMsg" :class="provisionOk ? 'ok' : 'err'">{{ provisionMsg }}</p>
              <div v-if="provisionResult && provisionResult.steps && provisionResult.steps.length" class="provision-steps">
                <h5 class="output-sidebar-subtitle small">{{ $t('quote.outputRepoSteps') }}</h5>
                <ul>
                  <li v-for="(s, i) in provisionResult.steps" :key="'pss-' + i">
                    <strong>{{ s.key }}</strong>：<span :class="s.ok ? 'ok' : 'err'">{{ s.message }}</span>
                  </li>
                </ul>
              </div>
              </div>
            </div>
          </div>
        </aside>
      </div>

      <div class="quote-save-bar">
        <div class="quote-save-bar-inner">
          <div class="quote-save-bar-left">
            <span v-if="autoSaveStatus === 'saved'" class="ok autosave-msg">{{ $t('quote.autoSaveSaved') }}</span>
            <span v-else-if="autoSaveStatus === 'error'" class="err autosave-msg">{{ $t('quote.autoSaveError') }}</span>
            <span v-else-if="autoSaveStatus === 'invalid'" class="warn autosave-msg">{{ $t('quote.autoSaveInvalid') }}</span>
            <span v-else-if="autoSaveStatus === 'stale_price_outputs'" class="warn autosave-msg">{{ $t('quote.autoSaveStalePrice') }}</span>
            <span v-if="saveMsg && !saveAllMsg" :class="saveOk ? 'ok' : 'err'">{{ saveMsg }}</span>
            <span v-if="saveAllMsg" :class="saveAllOk ? 'ok' : 'err'">{{ saveAllMsg }}</span>
          </div>
          <button type="button" class="btn secondary quote-save-all-btn" :disabled="saveAllLoading || saving || importFeatureLoading" @click="importCollabFeatureTable">
            {{ importFeatureLoading ? '…' : $t('quote.importCollabFeatureTable') }}
          </button>
          <button type="button" class="btn secondary quote-save-all-btn" :disabled="saveAllLoading || saving || linkTableLoading" @click="openLinkTableModal">
            {{ $t('quote.importFromCollabTable') }}
          </button>
          <button type="button" class="btn primary quote-save-all-btn" :disabled="saveAllLoading || saving" @click="saveAll">
            {{ saveAllLoading ? '…' : $t('quote.saveAll') }}
          </button>
        </div>
      </div>

      <!-- 从多维表带入需求 -->
      <div v-if="showLinkTableModal" class="drawer-mask" @click.self="closeLinkTableModal">
        <div class="drawer drawer-wide" @click.stop>
          <div class="drawer-header">
            <h3>{{ $t('quote.linkTableModalTitle') }}</h3>
            <button class="close-btn" @click="closeLinkTableModal">×</button>
          </div>
          <div class="drawer-body">
            <p class="hint">{{ $t('quote.linkTableModalHint') }}</p>
            <div v-if="linkTableLoading" class="placeholder">{{ $t('quote.loading') }}</div>
            <div v-else-if="!linkTableRows.length" class="hint">{{ $t('quote.linkTableEmpty') }}</div>
            <div v-else class="link-table-list">
              <label v-for="row in linkTableRows" :key="'ltr-' + row.recordId" class="link-table-row">
                <input type="checkbox" :value="row.recordId" v-model="linkTableSelectedIds" />
                <span class="link-table-title">{{ row.title }}</span>
                <span v-if="row.module" class="link-table-mod">{{ row.module }}</span>
              </label>
            </div>
            <div class="btn-row export-row" style="margin-top:16px">
              <button type="button" class="btn primary" :disabled="linkTableApplying || !linkTableSelectedCount" @click="applyLinkTableImport">
                {{ linkTableApplying ? '…' : $t('quote.linkTableApply') }}
              </button>
              <button type="button" class="btn secondary" @click="closeLinkTableModal">{{ $t('quote.provisionCancel') }}</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 创建仓库弹窗 -->
      <div v-if="showProvisionModal" class="drawer-mask" @click="closeProvisionModal">
        <div class="drawer" @click.stop>
          <div class="drawer-header">
            <h3>{{ $t('quote.provisionModalTitle') }}</h3>
            <button class="close-btn" @click="closeProvisionModal">×</button>
          </div>
          <div class="drawer-body">
            <div class="grid">
              <label class="full">{{ $t('quote.provisionRepoName') }} <input v-model="provisionForm.repoName" class="inp wide" :placeholder="$t('quote.provisionRepoNamePh')" /></label>
              <label>{{ $t('quote.provisionVisibility') }}
                <select v-model="provisionForm.repoPrivate" class="inp">
                  <option :value="true">Private</option>
                  <option :value="false">Public</option>
                </select>
              </label>
              <label class="full">{{ $t('quote.provisionDesc') }} <input v-model="provisionForm.description" class="inp wide" :placeholder="$t('quote.provisionDescPh')" /></label>
            </div>
            <div class="risk-grid">
              <label class="chk"><input type="checkbox" v-model="provisionForm.autoInit" /> {{ $t('quote.provisionOptReadme') }}</label>
              <label class="chk"><input type="checkbox" v-model="provisionForm.syncMd" /> {{ $t('quote.provisionOptMd') }}</label>
              <label class="chk"><input type="checkbox" v-model="provisionForm.syncCollabTable" /> {{ $t('quote.provisionOptCollab') }}</label>
              <label class="chk"><input type="checkbox" v-model="provisionForm.createWebhook" /> {{ $t('quote.provisionOptWebhook') }}</label>
              <label class="chk"><input type="checkbox" v-model="provisionForm.createAgentsMd" /> {{ $t('quote.provisionOptAgentsMd') }}</label>
            </div>
            <div class="btn-row export-row">
              <button type="button" class="btn primary" :disabled="provisioning" @click="runProvision">
                {{ provisioning ? $t('quote.provisionRunning') : $t('quote.provisionStart') }}
              </button>
              <button type="button" class="btn secondary" :disabled="provisioning" @click="closeProvisionModal">{{ $t('quote.provisionCancel') }}</button>
            </div>
            <p class="hint" style="margin-top:10px">{{ $t('quote.provisionFootnote') }}</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script>
import PartyBProfileEditModal from '../components/PartyBProfileEditModal.vue'

function emptyModule () {
  return {
    name: '',
    sortOrder: 0,
    deliverableKey: 'default',
    deliverableLabel: '',
    techStack: '',
    items: [{ name: '', complexity: 'standard', quantity: 1, excludedFromScale: false }]
  }
}

const DEFAULT_DISPUTE_RESOLUTION = '协商不成，提交被告住所地有管辖权的人民法院诉讼'

const TAX_INVOICE_OPTIONS = [
  { v: 'vat_special_13', l: '含税价（增值税专票，税率 13%）' },
  { v: 'vat_normal_13', l: '含税价（增值税普票，税率 13%）' },
  { v: 'vat_special_6', l: '含税价（增值税专票，税率 6%）' },
  { v: 'vat_normal_6', l: '含税价（增值税普票，税率 6%）' },
  { v: 'vat_special_1', l: '含税价（增值税专票，税率 1%）' },
  { v: 'vat_normal_1', l: '含税价（增值税普票，税率 1%）' },
  { v: 'vat_normal_exempt', l: '含税价（增值税普票，免税）' },
  { v: 'receipt', l: '含收据（非增值税发票）' },
  { v: 'price_excl_tax', l: '报价不含税，发票类型另行约定' },
  { v: 'other', l: '其他（见补充说明）' }
]

const SLA_PRESET_OPTIONS = [
  { k: 'workday_4h', l: '工作日 4 小时内响应' },
  { k: 'workday_8h', l: '工作日 8 小时内响应' },
  { k: 'urgent_2h', l: '紧急故障 2 小时内响应' },
  { k: 'fix_48h', l: '一般缺陷 48 小时内提供修复方案或补丁' },
  { k: 'fix_5d', l: '非紧急问题 5 个工作日内处理' },
  { k: 'remote_9_18', l: '远程协助支持（工作日 9:00–18:00）' },
  { k: 'exclude_disaster', l: '不含数据灾难恢复（另行约定）' }
]

const DEFAULT_SLA_KEYS = ['workday_4h', 'fix_48h', 'remote_9_18']

/** 工作日 4h / 8h 响应互斥：只保留数组中先出现的那一项 */
function dedupeMutexWorkdayResponseKeys (keys) {
  const out = [...keys]
  const i4 = out.indexOf('workday_4h')
  const i8 = out.indexOf('workday_8h')
  if (i4 >= 0 && i8 >= 0) {
    if (i4 < i8) out.splice(i8, 1)
    else out.splice(i4, 1)
  }
  return out
}

function normalizeTaxInvoiceFields (raw) {
  if (!raw || typeof raw !== 'object') {
    return { taxInvoicePreset: 'vat_special_13', taxInvoiceCustom: '' }
  }
  const preset = raw.taxInvoicePreset
  if (typeof preset === 'string' && TAX_INVOICE_OPTIONS.some(o => o.v === preset)) {
    return {
      taxInvoicePreset: preset,
      taxInvoiceCustom: raw.taxInvoiceCustom != null ? String(raw.taxInvoiceCustom) : ''
    }
  }
  const oldNote = raw.taxInvoiceNote != null ? String(raw.taxInvoiceNote).trim() : ''
  if (!oldNote) return { taxInvoicePreset: 'vat_special_13', taxInvoiceCustom: '' }
  const hit = TAX_INVOICE_OPTIONS.find(o => o.l === oldNote)
  if (hit) return { taxInvoicePreset: hit.v, taxInvoiceCustom: '' }
  return { taxInvoicePreset: 'other', taxInvoiceCustom: oldNote }
}

function normalizeMaintenanceSlaFields (raw) {
  const keys = Array.isArray(raw.maintenanceSlaKeys)
    ? raw.maintenanceSlaKeys.filter(k => typeof k === 'string' && SLA_PRESET_OPTIONS.some(o => o.k === k))
    : []
  const extra = raw.maintenanceSlaExtra != null ? String(raw.maintenanceSlaExtra) : ''
  const legacyNote = raw.maintenanceSlaNote != null ? String(raw.maintenanceSlaNote).trim() : ''
  if (!keys.length && legacyNote) {
    return { maintenanceSlaKeys: [], maintenanceSlaExtra: legacyNote }
  }
  if (!keys.length) {
    return { maintenanceSlaKeys: dedupeMutexWorkdayResponseKeys([...DEFAULT_SLA_KEYS]), maintenanceSlaExtra: extra }
  }
  return { maintenanceSlaKeys: dedupeMutexWorkdayResponseKeys(keys), maintenanceSlaExtra: extra }
}

function emptyAcceptanceTestCaseRow () {
  return {
    caseName: '',
    module: '',
    priority: '中',
    preconditions: '',
    testRole: '',
    steps: '',
    expectedResult: '',
    testResult: '待测试',
    remark: ''
  }
}

function normalizeAcceptanceTestCaseRow (raw) {
  if (!raw || typeof raw !== 'object') return emptyAcceptanceTestCaseRow()
  const trOk = ['待测试', '通过', '驳回']
  let testResult = raw.testResult != null ? String(raw.testResult).trim() : '待测试'
  if (!trOk.includes(testResult)) testResult = '待测试'
  const prOk = ['高', '中', '低']
  let priority = raw.priority != null ? String(raw.priority).trim() : '中'
  if (!prOk.includes(priority)) priority = '中'
  return {
    caseName: raw.caseName != null ? String(raw.caseName) : '',
    module: raw.module != null ? String(raw.module) : '',
    priority,
    preconditions: raw.preconditions != null ? String(raw.preconditions) : '',
    testRole: raw.testRole != null ? String(raw.testRole) : '',
    steps: raw.steps != null ? String(raw.steps) : '',
    expectedResult: raw.expectedResult != null ? String(raw.expectedResult) : '',
    testResult,
    remark: raw.remark != null ? String(raw.remark) : ''
  }
}

function defaultContractContext () {
  return {
    paymentPlan: [
      { phaseName: '签约', percent: 30, triggerNote: '合同签订后5个工作日内' },
      { phaseName: '阶段验收', percent: 40, triggerNote: '里程碑达成并通过阶段验收后' },
      { phaseName: '终验', percent: 30, triggerNote: '项目终验通过后7日内' }
    ],
    taxInvoicePreset: 'vat_special_13',
    taxInvoiceCustom: '',
    warrantyMonths: 3,
    maintenanceSlaKeys: [...DEFAULT_SLA_KEYS],
    maintenanceSlaExtra: '',
    deliverables: ['source_code', 'deploy_doc', 'api_doc'],
    acceptanceObjectionDays: 5,
    acceptanceCriteriaNote: '',
    acceptanceTestCases: [],
    milestones: [
      { name: '需求/范围确认', offsetDays: 7, note: '' },
      { name: '开发与联调', offsetDays: 30, note: '' },
      { name: 'UAT 与终验', offsetDays: 45, note: '' }
    ],
    disputeResolutionNote: DEFAULT_DISPUTE_RESOLUTION
  }
}

function normalizeContractContext (raw) {
  const base = defaultContractContext()
  if (!raw || typeof raw !== 'object') return JSON.parse(JSON.stringify(base))
  const pay = Array.isArray(raw.paymentPlan) && raw.paymentPlan.length
    ? raw.paymentPlan.map(p => ({
      phaseName: p.phaseName != null ? String(p.phaseName) : '',
      percent: p.percent != null ? Number(p.percent) : 0,
      triggerNote: p.triggerNote != null ? String(p.triggerNote) : ''
    }))
    : base.paymentPlan
  const del = Array.isArray(raw.deliverables) ? raw.deliverables.filter(Boolean) : base.deliverables
  const ms = Array.isArray(raw.milestones) && raw.milestones.length
    ? raw.milestones.map(m => ({
      name: m.name != null ? String(m.name) : '',
      offsetDays: m.offsetDays != null ? Number(m.offsetDays) : 0,
      note: m.note != null ? String(m.note) : ''
    }))
    : base.milestones
  const tax = normalizeTaxInvoiceFields(raw)
  const sla = normalizeMaintenanceSlaFields(raw)
  const dr = raw.disputeResolutionNote != null ? String(raw.disputeResolutionNote).trim() : ''
  const atc = Array.isArray(raw.acceptanceTestCases)
    ? raw.acceptanceTestCases.map(normalizeAcceptanceTestCaseRow)
    : (base.acceptanceTestCases || [])
  return {
    paymentPlan: pay,
    taxInvoicePreset: tax.taxInvoicePreset,
    taxInvoiceCustom: tax.taxInvoiceCustom,
    warrantyMonths: raw.warrantyMonths != null ? Math.max(0, Number(raw.warrantyMonths) || 0) : base.warrantyMonths,
    maintenanceSlaKeys: sla.maintenanceSlaKeys,
    maintenanceSlaExtra: sla.maintenanceSlaExtra,
    deliverables: del.length ? del : [...base.deliverables],
    acceptanceObjectionDays: raw.acceptanceObjectionDays != null ? Math.max(0, Number(raw.acceptanceObjectionDays) || 0) : base.acceptanceObjectionDays,
    acceptanceCriteriaNote: raw.acceptanceCriteriaNote != null ? String(raw.acceptanceCriteriaNote) : '',
    acceptanceTestCases: atc,
    milestones: ms,
    disputeResolutionNote: dr || DEFAULT_DISPUTE_RESOLUTION
  }
}

export default {
  name: 'QuoteProjectView',
  components: { PartyBProfileEditModal },
  data () {
    return {
      pageLoading: true,
      isNew: false,
      projectId: null,
      form: {
        id: null,
        name: '',
        projectType: 'website',
        techStack: 'vue_node',
        designType: 'need_design',
        dataMigration: 'none',
        concurrency: 'lt100',
        securityLevel: 'normal',
        deployType: 'cloud',
        status: 'draft',
        linkTableId: null,
        customerId: null,
        prdSummary: '',
        quoteSubjectMode: 'legal_entity',
        quoteVendorName: '',
        quoteContactInfo: '',
        quoteKind: 'single'
      },
      quoteValidityDays: '',
      quoteValidityDayKind: 'natural',
      quoteValidityLegacyNote: '',
      partyBProfile: {},
      showPartyBModal: false,
      modules: [emptyModule()],
      riskConfigs: [],
      priceConfigs: [],
      selectedRisks: [],
      urgencyRush: false,
      priceConfigId: null,
      audit: {
        changeLimit: false,
        acceptanceClear: false,
        paymentNodes: false,
        deployFee: false,
        maintenanceScope: false
      },
      calcResult: null,
      calculating: false,
      priceAdjusting: false,
      durationCoefficientOverride: 1.2,
      customEstimatedDurationDays: null,
      durationSaving: false,
      durationCoeffTouched: false,
      priceAdjustTarget: null,
      priceAdjustFactor: null,
      priceAdjustNote: '',
      saving: false,
      saveMsg: '',
      saveOk: false,
      showSaveValidationModal: false,
      saveValidationErrors: [],
      showPriceRegenModal: false,
      outputRegenAck: {},
      lastPersistedPriceFingerprint: null,
      priceBaselineCapturedForSession: false,
      showQuoteErrorGuideModal: false,
      quoteErrorGuideTitle: '',
      quoteErrorGuideBody: '',
      quoteErrorGuideHint: '',
      contract: { clientName: '', companyName: '', templateType: 'software_dev', editedContent: '' },
      contractGenLoading: false,
      contractMsg: '',
      contractOk: false,
      /** 仅启用项，供「从预设添加」下拉（在「报价配置」页维护） */
      presetItems: [],
      /** CRM 客户下拉（商务 Phase A） */
      customerOptions: [],
      restoringCalcPrefs: false,
      restoringProject: false,
      lastAutoSavedSnapshot: '',
      autoSaveDebounceTimer: null,
      autoSaveStatus: '',
      slaHintOpen: false,
      taxInvoiceOptions: TAX_INVOICE_OPTIONS,
      slaPresetOptions: SLA_PRESET_OPTIONS,
      calcPrefsDebounceTimer: null,
      /** 功能点表头「?」说明：`field:moduleIndex` 或 null */
      openTableHint: null,
      // 项目创建（GitHub provision）
      showProvisionModal: false,
      provisioning: false,
      provisionMsg: '',
      provisionOk: false,
      provisionResult: null,
      provisionMeta: {
        repoFullName: '',
        repoHtmlUrl: '',
        provisionStatus: '',
        provisionLastError: '',
        provisionSyncedToCollab: false,
        provisionSyncedAt: ''
      },
      provisionForm: {
        repoName: '',
        repoPrivate: true,
        description: '',
        autoInit: true,
        syncMd: true,
        syncCollabTable: true,
        createWebhook: true,
        createAgentsMd: true
      },
      provisionCloneCopied: false,
      agentLinkCopied: false,
      // #7 修复：侧边栏折叠状态从 localStorage 恢复
      outputSidebarCollapsed: localStorage.getItem('quote_sidebar_collapsed') === 'true',
      /** 侧边栏可折叠板块状态 */
      sidebarCollapsedSections: {
        attachments: true,
        contract: true,
        repo: true
      },
      artifactReady: {
        quoteHtml: false,
        quotePdf: false,
        quoteDocx: false,
        attFunction: false,
        attAcceptance: false,
        attMilestones: false,
        contractAi: false,
        contractBodySaved: false,
        contractHtml: false,
        contractPdf: false,
        contractDocx: false
      },
      quoteDocType: 'quoteHtml',
      contractDocType: 'contractHtml',
      attFunctionDocType: 'html',
      attAcceptanceDocType: 'html',
      attMilestonesDocType: 'html',
      saveAllLoading: false,
      saveAllMsg: '',
      saveAllOk: false,
      showLinkTableModal: false,
      linkTableLoading: false,
      linkTableRows: [],
      linkTableSelectedIds: [],
      linkTableApplying: false,
      importFeatureLoading: false,
      importFeatureMsg: '',
      contractContext: defaultContractContext(),
      /** 功能模块：manual | ai */
      moduleEntryMode: 'manual',
      // textarea 内显示的“本次要提交给 AI 的输入”（replace 模式下为完整原文；append 模式下仅显示新增部分）
      aiRequirementText: '',
      // 后端持久化保存的完整 AI 原文（append 模式下会追加到末尾）
      aiRequirementPersistedText: '',
      aiMergeMode: 'replace',
      aiMultiDeliverableMode: false,
      aiModuleParsing: false,
      aiFileExtracting: false,
      aiModuleMsg: '',
      aiModuleOk: false,
      aiAcceptanceParsing: false,
      aiAcceptanceMsg: '',
      aiAcceptanceOk: false,
      aiAcceptanceMergeMode: 'replace',
      aiFileName: '',
      // Agent 智能引导
      activeAgentSession: null,
      endedAgentSessions: [],
      showCreateAgentModal: false,
      agentBgText: '',
      agentCreating: false,
      /** 新建 Agent 会话：协作项目附件（与多维表项目级附件同源） */
      agentBgAttachLoading: false,
      agentBgAttachError: '',
      agentBgCollabProjectId: null,
      agentBgAvailableAttachments: [],
      agentBgSelectedAttachmentIds: [],
      agentBgUploading: false,
      deliverableOptions: [
        { k: 'source_code', l: '源代码' },
        { k: 'deploy_doc', l: '部署文档' },
        { k: 'api_doc', l: 'API 文档' },
        { k: 'db_script', l: '数据库脚本' },
        { k: 'test_report', l: '测试报告' },
        { k: 'user_manual', l: '操作说明' },
        { k: 'training', l: '远程培训/讲解' }
      ]
    }
  },
  computed: {
    aiCharCount () {
      return (this.aiRequirementText || '').length
    },
    isSolutionMode () {
      return (this.form.quoteKind || 'single') === 'solution'
    },
    pageTitle () {
      if (this.isNew) {
        return this.isSolutionMode ? '新建解决方案级报价' : '新建报价项目'
      }
      return this.isSolutionMode ? '编辑解决方案级报价' : '编辑报价项目'
    },
    quotePreviewable () {
      return this.quoteDocType === 'quoteHtml' || this.quoteDocType === 'quotePdf'
    },
    contractPreviewable () {
      return this.contractDocType === 'contractHtml' || this.contractDocType === 'contractPdf'
    },
    linkTableSelectedCount () {
      return Array.isArray(this.linkTableSelectedIds) ? this.linkTableSelectedIds.length : 0
    },
    /** 用于侦听报价偏好变化并防抖落库 */
    calcPrefsSnapshot () {
      return JSON.stringify({
        rk: this.selectedRisks,
        ur: this.urgencyRush,
        pc: this.priceConfigId,
        dc: this.durationCoefficientOverride,
        au: this.audit
      })
    },
    /** 用于整页自动保存（已存在项目） */
    projectPayloadSnapshot () {
      if (this.pageLoading || !this.projectId) return ''
      return JSON.stringify(this.payload())
    },
    riskConfigsForCalculator () {
      return (this.riskConfigs || []).filter(r => r.riskKey !== 'urgency_rush' && r.enabled)
    },
    urgencyRiskMeta () {
      return (this.riskConfigs || []).find(r => r.riskKey === 'urgency_rush')
    },
    resolvedQuotePreview () {
      const mode = this.form.quoteSubjectMode || 'legal_entity'
      const prof = this.partyBProfile || {}
      if (mode === 'manual') {
        return {
          vendorName: (this.form.quoteVendorName || '').trim(),
          contactInfo: (this.form.quoteContactInfo || '').trim()
        }
      }
      if (mode === 'natural_person') {
        const np = prof.naturalPerson && typeof prof.naturalPerson === 'object' ? prof.naturalPerson : {}
        const parts = []
        if (np.contactPhone) parts.push('电话：' + String(np.contactPhone).trim())
        if (np.email) parts.push('邮箱：' + String(np.email).trim())
        if (np.address) parts.push('地址：' + String(np.address).trim())
        return {
          vendorName: (np.fullName || '').trim(),
          contactInfo: parts.join('；')
        }
      }
      const parts = []
      if (prof.contactName) parts.push('联系人：' + String(prof.contactName).trim())
      if (prof.contactPhone) parts.push('电话：' + String(prof.contactPhone).trim())
      if (prof.address) parts.push('地址：' + String(prof.address).trim())
      return {
        vendorName: (prof.legalName || '').trim(),
        contactInfo: parts.join('；')
      }
    },
    quoteSubjectIncomplete () {
      const mode = this.form.quoteSubjectMode || 'legal_entity'
      if (mode === 'manual') return false
      const r = this.resolvedQuotePreview
      return !r.vendorName && !r.contactInfo
    },
    /** 与 projectId 一致，供 Agent 等接口使用（避免未赋值时请求 .../undefined/...） */
    quoteProjectIdForApi () {
      const pid = this.projectId != null ? Number(this.projectId) : NaN
      if (Number.isFinite(pid) && pid > 0) return pid
      const fid = this.form && this.form.id != null ? Number(this.form.id) : NaN
      if (Number.isFinite(fid) && fid > 0) return fid
      return null
    },
    /** 验收测试用例「归属模块」下拉：来自当前功能模块名称 */
    quoteModuleNameOptions () {
      const names = []
      const seen = new Set()
      for (const m of this.modules || []) {
        const n = (m.name && String(m.name).trim()) ? String(m.name).trim() : ''
        if (n && !seen.has(n)) {
          seen.add(n)
          names.push(n)
        }
      }
      return names
    },
    /** git clone 指令（HTTPS），用于侧栏一键复制 */
    cloneCommandText () {
      const name = (this.provisionMeta.repoFullName || '').trim()
      let u = (this.provisionMeta.repoHtmlUrl || '').trim()
      if (!u && name) u = 'https://github.com/' + name
      if (!u) return ''
      const base = u.endsWith('.git') ? u.replace(/\.git$/i, '') : u.replace(/\/$/, '')
      return 'git clone ' + base + '.git'
    },
    /** 按交付物键分组模块，保持 modules 数组顺序 */
    deliverableGroups () {
      const list = this.modules || []
      const order = []
      const byKey = new Map()
      for (let i = 0; i < list.length; i++) {
        const m = list[i]
        const raw = (m.deliverableKey && String(m.deliverableKey).trim()) ? String(m.deliverableKey).trim() : 'default'
        const k = raw || 'default'
        if (!byKey.has(k)) {
          byKey.set(k, { key: k, label: '', modules: [], indices: [] })
          order.push(k)
        }
        const g = byKey.get(k)
        const lab = (m.deliverableLabel && String(m.deliverableLabel).trim()) ? String(m.deliverableLabel).trim() : ''
        if (lab && !g.label) g.label = lab
        g.modules.push(m)
        g.indices.push(i)
      }
      return order.map(key => byKey.get(key))
    },
    requiredPriceRegenTasks () {
      if (!this.calcResult || !this.priceAmountsChangedSincePersisted) return []
      const ar = this.artifactReady || {}
      const tasks = []
      if (ar.quoteHtml || ar.quotePdf || ar.quoteDocx) {
        tasks.push({ key: 'quote', label: this.$t('quote.priceRegenTaskQuote') })
      }
      if (ar.attFunction) tasks.push({ key: 'attFunction', label: this.$t('quote.priceRegenTaskAttFunction') })
      if (ar.attAcceptance) tasks.push({ key: 'attAcceptance', label: this.$t('quote.priceRegenTaskAttAcceptance') })
      if (ar.attMilestones) tasks.push({ key: 'attMilestones', label: this.$t('quote.priceRegenTaskAttMilestones') })
      if (ar.contractAi || ar.contractBodySaved || ar.contractHtml || ar.contractPdf || ar.contractDocx) {
        tasks.push({ key: 'contract', label: this.$t('quote.priceRegenTaskContract') })
      }
      return tasks
    },
    priceAmountsChangedSincePersisted () {
      const cur = this.computePriceFingerprint()
      if (cur == null || this.lastPersistedPriceFingerprint == null) return false
      return cur !== this.lastPersistedPriceFingerprint
    },
    priceOutputsNeedRefreshHighlight () {
      return this.requiredPriceRegenTasks.length > 0
    },
    allPriceRegenAcked () {
      const tasks = this.requiredPriceRegenTasks
      if (!tasks.length) return true
      return tasks.every(t => this.outputRegenAck[t.key])
    }
  },
  created () {
    this.init()
  },
  mounted () {
    document.addEventListener('click', this.closeTableHintOnOutside)
    // 侧边栏 sticky 增强：监听滚动容器，动态切换 fixed 定位
    this._sidebarScrollHandler = this._handleSidebarScroll.bind(this)
    const scrollContainer = document.querySelector('.app-main')
    if (scrollContainer) {
      this._sidebarScrollContainer = scrollContainer
      scrollContainer.addEventListener('scroll', this._sidebarScrollHandler, { passive: true })
    }
  },
  beforeDestroy () {
    document.removeEventListener('click', this.closeTableHintOnOutside)
    if (this._sidebarScrollContainer && this._sidebarScrollHandler) {
      this._sidebarScrollContainer.removeEventListener('scroll', this._sidebarScrollHandler)
    }
    if (this.calcPrefsDebounceTimer) clearTimeout(this.calcPrefsDebounceTimer)
    if (this.autoSaveDebounceTimer) clearTimeout(this.autoSaveDebounceTimer)
  },
  watch: {
    '$route.params.id' () {
      this.lastPersistedPriceFingerprint = null
      this.priceBaselineCapturedForSession = false
      this.outputRegenAck = {}
      this.init()
    },
    moduleEntryMode (val) {
      if (val === 'agent' && this.quoteProjectIdForApi) {
        this.fetchAgentSessions()
      }
    },
    showCreateAgentModal (open) {
      if (open && this.quoteProjectIdForApi) {
        this.agentBgSelectedAttachmentIds = []
        this.loadAgentBackgroundAttachments()
      }
    },
      // 依据用户在“报价抬头/主体模板”选择的主体名，同步到 AI 合同的“我方公司名”
      'form.quoteSubjectMode': {
        immediate: true,
        handler () {
          this.syncContractCompanyNameFromSubject()
        }
      },
      'form.quoteVendorName': {
        immediate: true,
        handler () {
          // 仅 manual 模式下 quoteVendorName 才有意义，但同步逻辑统一处理
          this.syncContractCompanyNameFromSubject()
        }
      },
      partyBProfile: {
        immediate: true,
        deep: true,
        handler () {
          this.syncContractCompanyNameFromSubject()
        }
      },
    aiMergeMode (val) {
      // append 模式下不展示历史原文：只展示新增部分
      if (val === 'append') {
        this.aiRequirementText = ''
      } else {
        this.aiRequirementText = this.aiRequirementPersistedText || ''
      }
    },
    aiRequirementText (val) {
      // replace 模式下：textarea 内容即为完整原文，需同步到 persisted，保证后续 append 的“原有文本”准确
      if (this.aiMergeMode === 'replace') {
        this.aiRequirementPersistedText = val || ''
      }
    },
    quoteValidityDays (val) {
      const n = Number(val)
      if (Number.isFinite(n) && n > 0) this.quoteValidityLegacyNote = ''
    },
    calcPrefsSnapshot () {
      if (this.pageLoading || this.restoringCalcPrefs) return
      this.scheduleQuoteCalcPrefsSave()
    },
    priceConfigId (val, oldVal) {
      if (this.pageLoading || this.restoringCalcPrefs) return
      if (val == null || val === oldVal) return
      if (!this.durationCoeffTouched) {
        this.syncDurationCoefficientFromTier()
      }
    },
    projectPayloadSnapshot: {
      handler (val) {
        if (this.pageLoading || this.restoringProject || !this.projectId) return
        if (!val || val === this.lastAutoSavedSnapshot) return
        this.scheduleProjectAutoSave()
      }
    }
  },
  methods: {
    tableHintKey (moduleIndex, field) {
      return String(field) + ':' + String(moduleIndex)
    },
    isTableHintOpen (moduleIndex, field) {
      return this.openTableHint === this.tableHintKey(moduleIndex, field)
    },
    toggleTableHint (moduleIndex, field) {
      const k = this.tableHintKey(moduleIndex, field)
      this.openTableHint = this.openTableHint === k ? null : k
    },
    closeTableHintOnOutside () {
      this.openTableHint = null
      this.slaHintOpen = false
    },
    computePriceFingerprint () {
      const c = this.calcResult
      if (!c) return null
      const rawB = c.baselineFinalAmount != null ? c.baselineFinalAmount : c.finalAmount
      const rawA = c.adjustedFinalAmount != null ? c.adjustedFinalAmount : c.finalAmount
      const b = Number(rawB)
      const a = Number(rawA)
      if (!Number.isFinite(b) || !Number.isFinite(a)) return null
      return JSON.stringify({ b, a })
    },
    validateProjectPayload () {
      const errs = []
      const name = (this.form.name || '').trim()
      if (!name) errs.push(this.$t('quote.valErrName'))
      else if (name.length > 255) errs.push(this.$t('quote.valErrNameLen'))
      const mods = this.normalizeAiModules(this.modules)
      if (!mods.length) errs.push(this.$t('quote.valErrModules'))
      const sm = this.form.quoteSubjectMode
      if (sm && !['legal_entity', 'natural_person', 'manual'].includes(sm)) {
        errs.push(this.$t('quote.valErrSubject'))
      }
      const qk = this.form.quoteKind
      if (qk && qk !== 'single' && qk !== 'solution') {
        errs.push(this.$t('quote.valErrKind'))
      }
      return { ok: errs.length === 0, errors: errs }
    },
    persistPriceFingerprintAfterSave () {
      this.lastPersistedPriceFingerprint = this.computePriceFingerprint()
      this.outputRegenAck = {}
    },
    touchPriceRegenAck (scopeKey) {
      if (!scopeKey) return
      this.$set(this.outputRegenAck, scopeKey, true)
    },
    async runPriceRegenTask (key) {
      if (!this.projectId || !this.calcResult) return
      try {
        if (key === 'quote') await this.previewQuoteHtml()
        else if (key === 'attFunction') await this.previewAttachmentFunctionList()
        else if (key === 'attAcceptance') await this.previewAttachmentAcceptance()
        else if (key === 'attMilestones') await this.previewAttachmentMilestones()
        else if (key === 'contract') await this.runGenContract()
      } catch (e) {
        this.showQuoteError(
          this.$t('quote.priceRegenActionFailTitle'),
          (e.response && e.response.data && e.response.data.message) || (e.message || String(e)),
          this.$t('quote.priceRegenActionFailHint')
        )
      }
    },
    closePriceRegenModal () {
      this.showPriceRegenModal = false
    },
    showQuoteError (title, body, hint) {
      this.quoteErrorGuideTitle = title || this.$t('quote.errorGuideTitle')
      this.quoteErrorGuideBody = body || ''
      this.quoteErrorGuideHint = hint || ''
      this.showQuoteErrorGuideModal = true
    },
    /** 侧边栏滚动跟随：当侧边栏顶部滚出视口时切换为 fixed 定位 */
    _handleSidebarScroll () {
      const sidebar = this.$el && this.$el.querySelector('.quote-output-sidebar')
      if (!sidebar || !this._sidebarScrollContainer) return
      const container = this._sidebarScrollContainer
      const containerRect = container.getBoundingClientRect()
      const sidebarRect = sidebar.getBoundingClientRect()
      // 侧边栏原始位置（sticky top 值）
      const stickyTop = 16
      // 如果容器顶部在视口之上（用户已滚动），且侧边栏即将滚出视口
      if (container.scrollTop > 0) {
        sidebar.style.position = 'fixed'
        sidebar.style.top = stickyTop + 'px'
        sidebar.style.right = (containerRect.right - sidebarRect.right) + 'px'
        sidebar.style.width = sidebarRect.width + 'px'
      } else {
        sidebar.style.position = ''
        sidebar.style.top = ''
        sidebar.style.right = ''
        sidebar.style.width = ''
      }
    },
    async loadPartyBProfile () {
      try {
        const resp = await this.$http.get('/admin/quote/party-b-profile')
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.partyBProfile = { ...resp.data.data }
        } else {
          this.partyBProfile = {}
        }
      } catch (e) {
        this.partyBProfile = {}
      }
    },
    async loadCustomerOptions () {
      try {
        const resp = await this.$http.get('/admin/biz/customers', { params: { page: 1, pageSize: 500 } })
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.customerOptions = resp.data.data.items || []
        } else {
          this.customerOptions = []
        }
      } catch (e) {
        this.customerOptions = []
      }
    },
    onCustomerLinkChange (e) {
      const v = (e && e.target && e.target.value) || ''
      this.form.customerId = v === '' ? null : Number(v)
    },
    onPartyBProfileSaved () {
      this.loadPartyBProfile()
    },
    applyRiskConfigPayload (arr) {
      this.riskConfigs = (arr || []).map(r => ({
        id: r.id,
        riskKey: r.riskKey,
        label: r.label,
        defaultPct: Number(r.defaultPct),
        enabled: r.enabled === true || r.enabled === 1
      }))
    },
    applyPresetPickerPayload (arr) {
      this.presetItems = (arr || []).map(p => ({
        id: p.id,
        name: p.name,
        complexity: p.complexity || 'standard',
        category: p.category || '',
        enabled: p.enabled === true || p.enabled === 1
      })).filter(p => p.enabled)
    },
    formatRiskPct (n) {
      const x = Number(n)
      if (Number.isNaN(x)) return '0%'
      if (x >= 0) return '+' + x + '%'
      return x + '%'
    },
    formatCoeff (c) {
      if (c == null || c === '') return '1.2'
      const x = Number(c)
      return Number.isFinite(x) ? String(x) : '1.2'
    },
    formatPriceTierOption (p) {
      const coeff = p.durationCoefficient != null ? Number(p.durationCoefficient) : 1.2
      const c = Number.isFinite(coeff) && coeff > 0 ? coeff : 1.2
      return `${p.regionLabel} — ¥${p.pricePerDay}/天 ×${c}`
    },
    formatPresetOption (p) {
      const c = p.category ? p.category + ' · ' : ''
      return c + p.name
    },
    resetCalcPrefsUi () {
      this.selectedRisks = []
      this.urgencyRush = false
      this.durationCoeffTouched = false
      this.audit = {
        changeLimit: false,
        acceptanceClear: false,
        paymentNodes: false,
        deployFee: false,
        maintenanceScope: false
      }
      if (this.priceConfigs.length) {
        this.priceConfigId = this.priceConfigs[0].id
        this.syncDurationCoefficientFromTier()
      } else {
        this.priceConfigId = null
        this.durationCoefficientOverride = 1.2
      }
    },
    syncDurationCoefficientFromTier () {
      const p = (this.priceConfigs || []).find(x => Number(x.id) === Number(this.priceConfigId))
      const coeff = p && p.durationCoefficient != null ? Number(p.durationCoefficient) : 1.2
      this.durationCoefficientOverride = Number.isFinite(coeff) && coeff > 0 ? coeff : 1.2
    },
    mapModulesFromServer (mods) {
      if (!Array.isArray(mods) || !mods.length) {
        return [emptyModule()]
      }
      return mods.map((m, idx) => ({
        name: m.name,
        sortOrder: m.sortOrder != null ? m.sortOrder : idx,
        deliverableKey: m.deliverableKey || 'default',
        deliverableLabel: m.deliverableLabel || '',
        techStack: m.techStack != null ? String(m.techStack) : '',
        items: (m.items || []).map(it => ({
          name: it.name,
          complexity: it.complexity || 'standard',
          quantity: it.quantity || 1,
          excludedFromScale: !!it.excludedFromScale,
          linePriceSnap: it.linePriceSnap,
          linePriceAdjusted: it.linePriceAdjusted,
          estimatedDays: it.estimatedDays
        }))
      }))
    },
    applyModulesFromServer (mods) {
      this.modules = this.mapModulesFromServer(mods)
    },
    syncCustomDurationFromCalcResult () {
      if (this.calcResult && this.calcResult.estimatedDurationDays != null) {
        const d = Number(this.calcResult.estimatedDurationDays)
        this.customEstimatedDurationDays = Number.isFinite(d) ? d : null
      }
    },
    applyCalcResultFromApi (data, preserveHints = true) {
      if (!data) return
      const prevHints = preserveHints && this.calcResult ? this.calcResult.riskHints : null
      const prevLevel = preserveHints && this.calcResult ? this.calcResult.confidenceLevel : null
      this.calcResult = {
        ...data,
        riskHints: data.riskHints || prevHints || [],
        confidenceLevel: data.confidenceLevel || prevLevel || ''
      }
      this.syncCustomDurationFromCalcResult()
      this.persistPriceFingerprintAfterSave()
    },
    scrollToCalcResult () {
      const el = this.$refs.calcResultBox
      if (el && typeof el.scrollIntoView === 'function') {
        el.scrollIntoView({ behavior: 'smooth', block: 'nearest' })
      }
    },
    async refreshQuotePricing (pid) {
      const resp = await this.$http.get('/admin/quote/projects/' + pid)
      if (resp.data && resp.data.code === 0 && resp.data.data) {
        const d = resp.data.data
        if (Array.isArray(d.modules)) {
          this.applyModulesFromServer(d.modules)
        }
        if (d.latestResult) {
          this.applyCalcResultFromApi({
            ...d.latestResult,
            riskHints: (this.calcResult && this.calcResult.riskHints) || [],
            confidenceLevel: (this.calcResult && this.calcResult.confidenceLevel) || ''
          }, false)
        }
        await this.syncArtifactReadyFromServer()
        return true
      }
      return false
    },
    buildQuoteCalcPrefsPayload () {
      return {
        riskKeys: Array.isArray(this.selectedRisks) ? [...this.selectedRisks] : [],
        urgencyRush: !!this.urgencyRush,
        priceConfigId: this.priceConfigId,
        durationCoefficientOverride: this.durationCoefficientOverride,
        auditChecklist: { ...this.audit }
      }
    },
    applyQuoteCalcPrefs (prefs) {
      if (!prefs || typeof prefs !== 'object') return
      if (Array.isArray(prefs.riskKeys)) {
        this.selectedRisks = prefs.riskKeys.filter(k => typeof k === 'string')
      }
      if (typeof prefs.urgencyRush === 'boolean') this.urgencyRush = prefs.urgencyRush
      const pid = prefs.priceConfigId
      if (pid != null && this.priceConfigs.some(p => Number(p.id) === Number(pid))) {
        this.priceConfigId = Number(pid)
      }
      if (prefs.durationCoefficientOverride != null) {
        const c = Number(prefs.durationCoefficientOverride)
        if (Number.isFinite(c) && c > 0) {
          this.durationCoefficientOverride = c
          this.durationCoeffTouched = true
        }
      } else if (!this.durationCoeffTouched) {
        this.syncDurationCoefficientFromTier()
      }
      const ac = prefs.auditChecklist
      if (ac && typeof ac === 'object') {
        const keys = ['changeLimit', 'acceptanceClear', 'paymentNodes', 'deployFee', 'maintenanceScope']
        keys.forEach(k => {
          if (Object.prototype.hasOwnProperty.call(ac, k)) this.audit[k] = !!ac[k]
        })
      }
    },
    scheduleQuoteCalcPrefsSave () {
      if (this.calcPrefsDebounceTimer) clearTimeout(this.calcPrefsDebounceTimer)
      this.calcPrefsDebounceTimer = setTimeout(() => this.flushQuoteCalcPrefs(), 650)
    },
    async flushQuoteCalcPrefs () {
      if (this.pageLoading || this.restoringCalcPrefs || !this.projectId) return
      const body = this.buildQuoteCalcPrefsPayload()
      try {
        await this.$http.patch('/admin/quote/projects/' + this.projectId + '/calc-prefs', body)
      } catch (e) { /* 静默失败，避免打断编辑 */ }
    },
    applyPresetToModule (mi, ev) {
      const v = ev.target.value
      ev.target.value = ''
      if (!v) return
      const p = this.presetItems.find(x => String(x.id) === String(v))
      if (!p) return
      this.modules[mi].items.push({
        name: p.name,
        complexity: p.complexity || 'standard',
        quantity: 1,
        excludedFromScale: false,
        linePriceSnap: undefined,
        linePriceAdjusted: undefined
      })
    },
    async init () {
      const raw = this.$route.params.id
      this.isNew = raw === 'new'
      this.pageLoading = true
      this.calcResult = null
      this.saveMsg = ''
      try {
        const [r1, r2, r3] = await Promise.all([
          this.$http.get('/admin/quote/risk-config'),
          this.$http.get('/admin/quote/price-config'),
          this.$http.get('/admin/quote/preset-items')
        ])
        if (r1.data && r1.data.code === 0) this.applyRiskConfigPayload(r1.data.data)
        if (r2.data && r2.data.code === 0) {
          this.priceConfigs = r2.data.data || []
          if (this.priceConfigs.length && !this.priceConfigId) this.priceConfigId = this.priceConfigs[0].id
          if (!this.durationCoeffTouched) this.syncDurationCoefficientFromTier()
        }
        if (r3.data && r3.data.code === 0) this.applyPresetPickerPayload(r3.data.data)
        else this.presetItems = []
        await this.loadPartyBProfile()
        await this.loadCustomerOptions()
        if (this.isNew) {
          this.projectId = null
          const q = this.$route.query || {}
          const modeSol = q.mode === 'solution'
          this.form = {
            ...this.form,
            id: null,
            name: '',
            prdSummary: '',
            customerId: null,
            quoteSubjectMode: 'legal_entity',
            quoteVendorName: '',
            quoteContactInfo: '',
            quoteKind: modeSol ? 'solution' : 'single'
          }
          this.quoteValidityDays = ''
          this.quoteValidityDayKind = 'natural'
          this.quoteValidityLegacyNote = ''
          this.modules = [emptyModule()]
          this.contractContext = normalizeContractContext(null)
          this.aiRequirementText = ''
          this.aiRequirementPersistedText = ''
          this.aiMergeMode = 'replace'
          this.aiMultiDeliverableMode = false
          this.resetCalcPrefsUi()
          this.resetArtifactReady()
          this.priceBaselineCapturedForSession = false
          this.lastPersistedPriceFingerprint = null
          this.outputRegenAck = {}
          if (q.fromWizard === '1') {
            this.applyWizardPayload()
          }
        } else {
          this.projectId = Number(raw)
          await this.loadProject(this.projectId)
          // 从向导跳转到已创建的项目时，应用 payload 覆盖 modules 并自动解析
          const q = this.$route.query || {}
          if (q.fromWizard === '1') {
            this.applyWizardPayload()
          }
        }
      } catch (e) {
        if (e.response && e.response.status === 401) this.$router.push({ name: 'login' })
      } finally {
        this.pageLoading = false
      }
    },
    async loadProject (id) {
      this.restoringProject = true
      // #4 修复：loadProject 开始时标记 calcResult 为加载中，避免显示旧数据
      this._calcResultLoading = true
      try {
        const resp = await this.$http.get('/admin/quote/projects/' + id)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const d = resp.data.data
          this.form.id = d.id != null ? d.id : id
          this.resetArtifactReady()
          this.restoringCalcPrefs = true
          try {
            this.form.name = d.name || ''
            this.form.projectType = d.projectType || 'other'
            this.form.techStack = d.techStack || 'vue_node'
            this.form.designType = d.designType || 'need_design'
            this.form.dataMigration = d.dataMigration || 'none'
            this.form.concurrency = d.concurrency || 'lt100'
            this.form.securityLevel = d.securityLevel || 'normal'
            this.form.deployType = d.deployType || 'cloud'
            this.form.status = d.status || 'draft'
            this.form.linkTableId = d.linkTableId
            this.form.customerId = d.customerId != null ? Number(d.customerId) : null
            this.form.prdSummary = d.prdSummary || ''
            this.aiRequirementPersistedText = d.aiRequirementText || ''
            this.aiRequirementText = this.aiMergeMode === 'append' ? '' : (this.aiRequirementPersistedText || '')
            this.form.quoteSubjectMode = d.quoteSubjectMode || 'legal_entity'
            this.form.quoteKind = d.quoteKind || 'single'
            this.form.quoteVendorName = d.quoteVendorName || ''
            this.form.quoteContactInfo = d.quoteContactInfo || ''
            this.applyQuoteValidityFromServer(d.quoteValidityNote || '')
            this.contractContext = normalizeContractContext(d.quoteContractContext)
            // #1 修复：增量合并 modules，避免整体替换导致失焦和闪烁
            const mods = d.modules || []
            this.applyModulesFromServer(mods.length ? mods : [emptyModule()])
            if (d.quoteCalcPrefs) {
              this.applyQuoteCalcPrefs(d.quoteCalcPrefs)
            }
            if (d.latestResult) {
              this.applyCalcResultFromApi({
                ...d.latestResult,
                riskHints: d.latestResult.riskHints || [],
                confidenceLevel: d.latestResult.confidenceLevel || ''
              }, false)
            } else {
              this.calcResult = null
              this.customEstimatedDurationDays = null
            }
            this._calcResultLoading = false
            this.provisionMeta = {
              repoFullName: d.githubRepoFullName || '',
              repoHtmlUrl: d.githubRepoHtmlUrl || '',
              provisionStatus: d.provisionStatus || '',
              provisionLastError: d.provisionLastError || '',
              provisionSyncedToCollab: d.provisionSyncedToCollab === true,
              provisionSyncedAt: d.provisionSyncedAt || ''
            }
            if (!this.provisionForm.repoName) {
              this.provisionForm.repoName = this.suggestRepoName()
              this.provisionForm.description = this.suggestRepoDesc()
            }
            await this.loadContractIfAny()
            await this.syncArtifactReadyFromServer()
          } finally {
            // #3 修复：同步重置 restoringProject，不再延迟到 $nextTick
            this.restoringCalcPrefs = false
            this.lastAutoSavedSnapshot = JSON.stringify(this.payload())
            this.restoringProject = false
            if (!this.isNew && this.projectId && !this.priceBaselineCapturedForSession) {
              this.lastPersistedPriceFingerprint = this.computePriceFingerprint()
              this.priceBaselineCapturedForSession = true
            }
          }
        } else {
          this.restoringProject = false
          this._calcResultLoading = false
        }
      } catch (e) {
        this.restoringProject = false
        this._calcResultLoading = false
        throw e
      }
    },
    // #7 修复：侧边栏折叠状态持久化
    toggleOutputSidebar () {
      this.outputSidebarCollapsed = !this.outputSidebarCollapsed
      localStorage.setItem('quote_sidebar_collapsed', String(this.outputSidebarCollapsed))
    },
    suggestRepoName () {
      const base = (this.form.name || '').trim()
      const clean = base
        .toLowerCase()
        .replace(/[^a-z0-9\\-\\s_]+/g, '')
        .replace(/\\s+/g, '-')
        .replace(/_+/g, '-')
        .replace(/-+/g, '-')
        .replace(/^-|-$/g, '')
      if (clean) return `autoattend-${clean}`.slice(0, 80)
      return `autoattend-quote-${this.projectId || 'new'}`
    },
    suggestRepoDesc () {
      const name = (this.form.name || '').trim()
      return name ? `流帮Project 报价项目：${name}` : '流帮Project 报价项目'
    },
    resetArtifactReady () {
      const keys = Object.keys(this.artifactReady || {})
      keys.forEach(k => this.$set(this.artifactReady, k, false))
    },
    markArtifactReady (key) {
      if (!key || this.artifactReady == null || !Object.prototype.hasOwnProperty.call(this.artifactReady, key)) return
      this.$set(this.artifactReady, key, true)
    },
    async syncArtifactReadyFromServer () {
      const hasEdited = (this.contract.editedContent || '').trim().length > 0
      if (hasEdited) {
        // contractAi / contractBodySaved 来自「合同草稿」而不是文件导出落库
        this.markArtifactReady('contractAi')
        this.markArtifactReady('contractBodySaved')
      }

      // quote / contract 的 HTML/PDF/DOCX 落库状态：由服务端基于 biz_quote_document 归档结果驱动
      if (this.calcResult && this.calcResult.id) {
        try {
          const resp = await this.$http.get(`/admin/quote/results/${this.calcResult.id}/artifacts`)
          if (resp.data && resp.data.code === 0 && resp.data.data) {
            const d = resp.data.data
            if (d.quoteHtml) this.markArtifactReady('quoteHtml')
            if (d.quotePdf) this.markArtifactReady('quotePdf')
            if (d.quoteDocx) this.markArtifactReady('quoteDocx')

            if (d.contractHtml) this.markArtifactReady('contractHtml')
            if (d.contractPdf) this.markArtifactReady('contractPdf')
            if (d.contractDocx) this.markArtifactReady('contractDocx')
          }
        } catch (e) {
          // 失败不阻断页面：最多影响绿色状态判断
        }
      }
    },
    async openLinkTableModal () {
      if (!this.projectId) return
      this.showLinkTableModal = true
      this.linkTableLoading = true
      this.linkTableRows = []
      this.linkTableSelectedIds = []
      try {
        const resp = await this.$http.get('/admin/quote/projects/' + this.projectId + '/link-table-requirements')
        if (resp.data && resp.data.code === 0 && Array.isArray(resp.data.data)) {
          this.linkTableRows = resp.data.data
        } else {
          this.linkTableRows = []
        }
      } catch (e) {
        this.linkTableRows = []
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.linkTableLoadFail'))
      } finally {
        this.linkTableLoading = false
      }
    },
    closeLinkTableModal () {
      this.showLinkTableModal = false
    },
    async applyLinkTableImport () {
      const ids = (this.linkTableSelectedIds || []).map(id => Number(id)).filter(id => id > 0)
      if (!ids.length || !this.projectId) return
      this.linkTableApplying = true
      try {
        const resp = await this.$http.post('/admin/quote/projects/' + this.projectId + '/link-table-requirements/apply', { recordIds: ids })
        if (resp.data && resp.data.code === 0) {
          const n = (resp.data.data && resp.data.data.importedCount) || 0
          await this.loadProject(this.projectId)
          alert(this.$t('quote.linkTableApplyOk', { n }))
          this.closeLinkTableModal()
        } else {
          alert((resp.data && resp.data.message) || this.$t('quote.linkTableApplyFail'))
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.linkTableApplyFail'))
      } finally {
        this.linkTableApplying = false
      }
    },
    async importCollabFeatureTable () {
      if (!this.projectId) return
      this.importFeatureLoading = true
      try {
        const resp = await this.$http.post('/admin/quote/projects/' + this.projectId + '/collab/import-feature-table')
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const cp = resp.data.data.collabProjectId
          const n = resp.data.data.syncedCount != null ? resp.data.data.syncedCount : 0
          alert(this.$t('quote.importFeatureOk', { n }))
          this.$router.push({ name: 'collab-table', params: { projectId: String(cp) }, query: { purpose: 'feature_backlog' } })
        } else {
          alert((resp.data && resp.data.message) || this.$t('quote.importFeatureFail'))
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.importFeatureFail'))
      } finally {
        this.importFeatureLoading = false
      }
    },
    async saveAll () {
      if (this.pageLoading) return
      if (this.autoSaveDebounceTimer) {
        clearTimeout(this.autoSaveDebounceTimer)
        this.autoSaveDebounceTimer = null
      }
      if (this.calcPrefsDebounceTimer) {
        clearTimeout(this.calcPrefsDebounceTimer)
        this.calcPrefsDebounceTimer = null
      }
      this.saveAllLoading = true
      this.saveAllMsg = ''
      this.saveAllOk = false
      this.saveMsg = ''
      try {
        await this.saveProject()
        if (!this.saveOk) {
          this.saveAllOk = false
          this.saveAllMsg = this.saveMsg || this.$t('quote.saveAllFail')
          return
        }
        if (this.projectId) {
          await this.$http.patch('/admin/quote/projects/' + this.projectId + '/calc-prefs', this.buildQuoteCalcPrefsPayload())
        }
        let contractErr = false
        if (this.calcResult && this.calcResult.id) {
          try {
            const resp = await this.$http.put('/admin/quote/results/' + this.calcResult.id + '/contract', {
              editedContent: this.contract.editedContent
            })
            if (!resp.data || resp.data.code !== 0) contractErr = true
            else {
              this.markArtifactReady('contractBodySaved')
            }
          } catch (e) {
            contractErr = true
          }
        }
        this.lastAutoSavedSnapshot = JSON.stringify(this.payload())
        if (contractErr) {
          this.saveAllOk = false
          this.saveAllMsg = this.$t('quote.saveAllPartial')
        } else {
          this.saveAllOk = true
          this.saveAllMsg = this.$t('quote.saveAllOk')
        }
      } catch (e) {
        this.saveAllOk = false
        this.saveAllMsg = (e.response && e.response.data && e.response.data.message) || this.$t('quote.saveAllFail')
      } finally {
        this.saveAllLoading = false
      }
    },
    openProvisionModal () {
      this.provisionMsg = ''
      this.provisionOk = false
      this.provisionResult = null
      if (!this.provisionForm.repoName) {
        this.provisionForm.repoName = this.suggestRepoName()
      }
      if (!this.provisionForm.description) {
        this.provisionForm.description = this.suggestRepoDesc()
      }
      this.showProvisionModal = true
    },
    closeProvisionModal () {
      if (this.provisioning) return
      this.showProvisionModal = false
    },
    copyCloneCommand () {
      const t = this.cloneCommandText
      if (!t) return
      const done = () => {
        this.provisionCloneCopied = true
        setTimeout(() => { this.provisionCloneCopied = false }, 2000)
      }
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(t).then(done).catch(() => this.fallbackCopyClone(t, done))
      } else {
        this.fallbackCopyClone(t, done)
      }
    },
    fallbackCopyClone (text, done) {
      const ta = document.createElement('textarea')
      ta.value = text
      document.body.appendChild(ta)
      ta.select()
      try {
        document.execCommand('copy')
        if (typeof done === 'function') done()
      } catch (e) { /* ignore */ }
      document.body.removeChild(ta)
    },
    fallbackCopyText (text, done) {
      const ta = document.createElement('textarea')
      ta.value = text
      ta.style.position = 'fixed'
      ta.style.opacity = '0'
      document.body.appendChild(ta)
      ta.select()
      try {
        document.execCommand('copy')
        if (typeof done === 'function') done()
      } catch (e) { /* ignore */ }
      document.body.removeChild(ta)
    },
    async runProvision () {
      if (!this.projectId) return
      const repoName = (this.provisionForm.repoName || '').trim()
      if (!repoName) {
        this.provisionOk = false
        this.provisionMsg = '请填写仓库名'
        return
      }
      this.provisioning = true
      this.provisionMsg = ''
      this.provisionOk = false
      this.provisionResult = null
      try {
        const body = {
          repoName: repoName,
          repoPrivate: this.provisionForm.repoPrivate === true,
          description: (this.provisionForm.description || '').trim(),
          autoInit: this.provisionForm.autoInit === true,
          syncMd: this.provisionForm.syncMd === true,
          syncCollabTable: this.provisionForm.syncCollabTable === true,
          createWebhook: this.provisionForm.createWebhook === true,
          createAgentsMd: this.provisionForm.createAgentsMd === true
        }
          // 组件点击埋点：由“报价项目创建/Provision”触发
          this.$http.post('/admin/ops/events/component-click', {
            componentKey: 'hub_quote',
            coreApiKey: 'quote_provision'
          }).catch(() => {})
        const resp = await this.$http.post(`/admin/quote/projects/${this.projectId}/provision`, body, { timeout: 120000 })
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.provisionResult = resp.data.data
          if (resp.data.data.blocked === true || resp.data.data.status === 'quota_blocked') {
            this.provisionOk = false
            this.provisionMsg = resp.data.data.message || '当前套餐上限已达，暂不可创建新仓库，请及时升级/续费。'
            return
          }
          this.provisionOk = true
          this.provisionMsg = '已提交创建'
          await this.loadProject(this.projectId)
          this.showProvisionModal = false
        } else {
          this.provisionOk = false
          this.provisionMsg = (resp.data && resp.data.message) || '创建失败'
        }
      } catch (e) {
        this.provisionOk = false
        this.provisionMsg = (e.response && e.response.data && e.response.data.message) || '网络错误'
      } finally {
        this.provisioning = false
      }
    },
    async loadContractIfAny () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.get('/admin/quote/results/' + this.calcResult.id + '/contract')
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const c = resp.data.data
          this.contract.clientName = c.clientName || ''
          this.contract.companyName = c.companyName || ''
          this.contract.templateType = c.templateType || 'software_dev'
          this.contract.editedContent = c.editedContent || c.aiRawResponse || ''
          // 用“主体模板选择”的确定性信息覆盖，避免用户再次手填造成偏差
          this.syncContractCompanyNameFromSubject()
        }
      } catch (e) { /* 404 ok */ }
    },
    syncContractCompanyNameFromSubject () {
      const mode = this.form.quoteSubjectMode || 'legal_entity'
      const prof = this.partyBProfile || {}
      if (mode === 'manual') {
        const v = (this.form.quoteVendorName || '').trim()
        this.contract.companyName = v
        return
      }
      if (mode === 'natural_person') {
        const np = prof.naturalPerson && typeof prof.naturalPerson === 'object' ? prof.naturalPerson : {}
        const n = (np.fullName || np.name || '').toString().trim()
        this.contract.companyName = n
        return
      }
      // legal_entity 默认
      const ln = (prof.legalName || '').toString().trim()
      this.contract.companyName = ln
    },
    applyQuoteValidityFromServer (raw) {
      const s = (raw || '').trim()
      this.quoteValidityLegacyNote = ''
      const zh = s.match(/自本报价单出具之日起\s*(\d+)\s*个\s*(自然日|工作日)/)
      if (zh) {
        this.quoteValidityDays = parseInt(zh[1], 10)
        this.quoteValidityDayKind = zh[2] === '工作日' ? 'workday' : 'natural'
        return
      }
      const en = s.match(/^Valid for\s+(\d+)\s+(calendar days|working days)\s+from the date of this quotation\.?$/i)
      if (en) {
        this.quoteValidityDays = parseInt(en[1], 10)
        this.quoteValidityDayKind = /working/i.test(en[2]) ? 'workday' : 'natural'
        return
      }
      if (s) this.quoteValidityLegacyNote = s
      this.quoteValidityDays = ''
      this.quoteValidityDayKind = 'natural'
    },
    buildQuoteValidityNoteForPayload () {
      const n = Number(this.quoteValidityDays)
      if (Number.isFinite(n) && n > 0) {
        const isEn = this.$i18n && this.$i18n.locale === 'en'
        if (isEn) {
          const unit = this.quoteValidityDayKind === 'workday' ? 'working days' : 'calendar days'
          return `Valid for ${n} ${unit} from the date of this quotation.`
        }
        const unit = this.quoteValidityDayKind === 'workday' ? '工作日' : '自然日'
        return `自本报价单出具之日起 ${n} 个${unit}`
      }
      return (this.quoteValidityLegacyNote || '').trim()
    },
    payload () {
      return {
        name: this.form.name,
        projectType: this.form.projectType,
        techStack: this.form.techStack,
        designType: this.form.designType,
        dataMigration: this.form.dataMigration,
        concurrency: this.form.concurrency,
        securityLevel: this.form.securityLevel,
        deployType: this.form.deployType,
        status: this.form.status,
        linkTableId: this.form.linkTableId,
        customerId: this.form.customerId != null ? this.form.customerId : null,
        prdSummary: this.form.prdSummary,
        aiRequirementText: this.aiMergeMode === 'append' ? (this.aiRequirementPersistedText || '') : (this.aiRequirementText || ''),
        quoteSubjectMode: this.form.quoteSubjectMode || 'legal_entity',
        quoteKind: this.form.quoteKind || 'single',
        quoteVendorName: this.form.quoteVendorName || '',
        quoteContactInfo: this.form.quoteContactInfo || '',
        quoteValidityNote: this.buildQuoteValidityNoteForPayload(),
        modules: this.modules.map((m, mi) => ({
          name: m.name,
          sortOrder: m.sortOrder != null ? m.sortOrder : mi,
          deliverableKey: (m.deliverableKey && String(m.deliverableKey).trim()) ? String(m.deliverableKey).trim() : 'default',
          deliverableLabel: m.deliverableLabel != null ? String(m.deliverableLabel).trim() : '',
          techStack: (m.techStack && String(m.techStack).trim()) ? String(m.techStack).trim() : null,
          items: (m.items || []).filter(it => it.name && String(it.name).trim()).map(it => ({
            name: String(it.name).trim(),
            complexity: it.complexity || 'standard',
            quantity: Math.max(1, Number(it.quantity) || 1),
            excludedFromScale: !!it.excludedFromScale
          }))
        })).filter(m => m.name && String(m.name).trim()),
        quoteCalcPrefs: this.buildQuoteCalcPrefsPayload(),
        quoteContractContext: {
          paymentPlan: (this.contractContext.paymentPlan || []).map(p => ({
            phaseName: p.phaseName,
            percent: Math.max(0, Math.min(100, Number(p.percent) || 0)),
            triggerNote: p.triggerNote || ''
          })),
          taxInvoiceNote: this.buildTaxInvoiceNote(),
          taxInvoicePreset: this.contractContext.taxInvoicePreset,
          taxInvoiceCustom: this.contractContext.taxInvoiceCustom || '',
          warrantyMonths: Math.max(0, Number(this.contractContext.warrantyMonths) || 0),
          maintenanceSlaNote: this.buildMaintenanceSlaNote(),
          maintenanceSlaKeys: [...(this.contractContext.maintenanceSlaKeys || [])],
          maintenanceSlaExtra: (this.contractContext.maintenanceSlaExtra || '').trim(),
          deliverables: [...(this.contractContext.deliverables || [])],
          acceptanceObjectionDays: Math.max(0, Number(this.contractContext.acceptanceObjectionDays) || 0),
          acceptanceCriteriaNote: this.contractContext.acceptanceCriteriaNote || '',
          acceptanceTestCases: (this.contractContext.acceptanceTestCases || []).map(normalizeAcceptanceTestCaseRow),
          milestones: (this.contractContext.milestones || []).map(m => ({
            name: m.name || '',
            offsetDays: Math.max(0, Number(m.offsetDays) || 0),
            note: m.note || ''
          })),
          disputeResolutionNote: this.contractContext.disputeResolutionNote || ''
        }
      }
    },
    buildTaxInvoiceNote () {
      const ctx = this.contractContext
      if (ctx.taxInvoicePreset === 'other') {
        return (ctx.taxInvoiceCustom || '').trim() || '其他（待补充）'
      }
      const opt = TAX_INVOICE_OPTIONS.find(o => o.v === ctx.taxInvoicePreset)
      return opt ? opt.l : (ctx.taxInvoiceCustom || '').trim()
    },
    buildMaintenanceSlaNote () {
      const parts = (this.contractContext.maintenanceSlaKeys || []).map(k => {
        const o = SLA_PRESET_OPTIONS.find(x => x.k === k)
        return o ? o.l : ''
      }).filter(Boolean)
      const extra = (this.contractContext.maintenanceSlaExtra || '').trim()
      if (extra) parts.push(extra)
      return parts.join('；')
    },
    scheduleProjectAutoSave () {
      if (this.autoSaveDebounceTimer) clearTimeout(this.autoSaveDebounceTimer)
      this.autoSaveDebounceTimer = setTimeout(() => this.flushProjectAutoSave(), 1200)
    },
    async flushProjectAutoSave () {
      // #2 修复：添加互斥锁检查，防止与计算/调价竞态
      if (this.pageLoading || this.restoringProject || !this.projectId || this.saving || this.calculating || this.priceAdjusting) return
      const v = this.validateProjectPayload()
      if (!v.ok) {
        this.autoSaveStatus = 'invalid'
        return
      }
      if (this.requiredPriceRegenTasks.length > 0 && !this.allPriceRegenAcked) {
        this.autoSaveStatus = 'stale_price_outputs'
        return
      }
      const body = this.payload()
      const snap = JSON.stringify(body)
      if (snap === this.lastAutoSavedSnapshot) return
      try {
        await this.$http.put('/admin/quote/projects/' + this.projectId, body)
        this.lastAutoSavedSnapshot = snap
        this.autoSaveStatus = 'saved'
        this.persistPriceFingerprintAfterSave()
        setTimeout(() => {
          if (this.autoSaveStatus === 'saved') this.autoSaveStatus = ''
        }, 2500)
      } catch (e) {
        this.autoSaveStatus = 'error'
      }
    },
    toggleSlaKey (key, ev) {
      const arr = this.contractContext.maintenanceSlaKeys
      if (ev.target.checked) {
        if (key === 'workday_4h' || key === 'workday_8h') {
          const other = key === 'workday_4h' ? 'workday_8h' : 'workday_4h'
          const j = arr.indexOf(other)
          if (j >= 0) arr.splice(j, 1)
        }
        if (!arr.includes(key)) arr.push(key)
      } else {
        const i = arr.indexOf(key)
        if (i >= 0) arr.splice(i, 1)
      }
    },
    async saveProject () {
      if (this.autoSaveDebounceTimer) {
        clearTimeout(this.autoSaveDebounceTimer)
        this.autoSaveDebounceTimer = null
      }
      const v = this.validateProjectPayload()
      if (!v.ok) {
        this.saveValidationErrors = v.errors
        this.showSaveValidationModal = true
        this.saveOk = false
        this.saveMsg = ''
        return
      }
      if (!this.isNew && this.requiredPriceRegenTasks.length > 0 && !this.allPriceRegenAcked) {
        this.showPriceRegenModal = true
        this.saveOk = false
        this.saveMsg = ''
        return
      }
      this.saving = true
      this.saveMsg = ''
      try {
        const body = this.payload()
        if (this.isNew) {
          const resp = await this.$http.post('/admin/quote/projects', body)
          if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.id) {
            this.saveOk = true
            this.saveMsg = '已创建'
            const newId = resp.data.data.id
            this.projectId = newId
            this.form.id = newId
            this.isNew = false
            await this.$router.replace({ name: 'quote-project', params: { id: String(newId) } })
            this.lastAutoSavedSnapshot = JSON.stringify(body)
            await this.loadProject(newId)
            this.persistPriceFingerprintAfterSave()
          } else {
            this.saveOk = false
            this.saveMsg = (resp.data && resp.data.message) || '失败'
            this.showQuoteError(this.$t('quote.saveServerFailTitle'), this.saveMsg, this.$t('quote.saveServerFailHint'))
          }
        } else {
          const resp = await this.$http.put('/admin/quote/projects/' + this.projectId, body)
          if (resp.data && resp.data.code === 0) {
            this.saveOk = true
            this.saveMsg = '已保存'
            this.lastAutoSavedSnapshot = JSON.stringify(body)
            await this.loadProject(this.projectId)
            this.persistPriceFingerprintAfterSave()
          } else {
            this.saveOk = false
            this.saveMsg = (resp.data && resp.data.message) || '失败'
            this.showQuoteError(this.$t('quote.saveServerFailTitle'), this.saveMsg, this.$t('quote.saveServerFailHint'))
          }
        }
      } catch (e) {
        this.saveOk = false
        const data = e.response && e.response.data
        const msg = (data && (data.message || data.error)) || '网络错误'
        this.saveMsg = msg
        const status = e.response && e.response.status
        const hint = status === 400
          ? this.$t('quote.saveHttp400Hint')
          : (status >= 500 || (data && data.code === 50000))
            ? this.$t('quote.saveServerFailHint')
            : this.$t('quote.saveNetworkHint')
        this.showQuoteError(this.$t('quote.saveServerFailTitle'), msg, hint)
      } finally {
        this.saving = false
      }
    },
    onAiRequirementFile (ev) {
      const f = ev.target && ev.target.files && ev.target.files[0]
      if (!f) return
      this.aiFileName = f.name
      ev.target.value = ''

      const lower = (f.name || '').toLowerCase()
      const isPlain = lower.endsWith('.txt') || lower.endsWith('.md') || lower.endsWith('.markdown')
      const isBinaryDoc = lower.endsWith('.pdf') || lower.endsWith('.doc') || lower.endsWith('.docx') || lower.endsWith('.rtf')

      if (!isPlain && !isBinaryDoc) {
        this.aiModuleOk = false
        this.aiModuleMsg = this.$t('quote.aiModuleUnsupportedFile')
        return
      }

      if (isPlain) {
        const reader = new FileReader()
        reader.onload = () => {
          const t = typeof reader.result === 'string' ? reader.result : ''
          if (t) {
            this.appendAiRequirementText(t)
            this.aiModuleOk = true
            this.aiModuleMsg = ''
          }
        }
        reader.onerror = () => {
          this.aiModuleOk = false
          this.aiModuleMsg = this.$t('quote.aiModuleFileReadFail')
        }
        reader.readAsText(f, 'UTF-8')
        return
      }

      this.aiFileExtracting = true
      this.aiModuleMsg = ''
      const form = new FormData()
      form.append('file', f)
      this.$http.post('/admin/quote/ai/extract-requirement-text', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
        timeout: 120000
      }).then(resp => {
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const text = resp.data.data.text || ''
          if (!String(text).trim()) {
            this.aiModuleOk = false
            this.aiModuleMsg = this.$t('quote.aiModuleExtractEmpty')
            return
          }
          this.appendAiRequirementText(text)
          this.aiModuleOk = true
          this.aiModuleMsg = resp.data.data.truncated ? this.$t('quote.aiModuleExtractTruncated') : ''
        } else {
          this.aiModuleOk = false
          this.aiModuleMsg = (resp.data && resp.data.message) || this.$t('quote.aiModuleExtractFail')
        }
      }).catch(e => {
        this.aiModuleOk = false
        const data = e.response && e.response.data
        this.aiModuleMsg = (data && data.message) || this.$t('quote.aiModuleExtractFail')
      }).finally(() => {
        this.aiFileExtracting = false
      })
    },
    appendAiRequirementText (text) {
      const t = String(text || '').trim()
      if (!t) return
      this.aiRequirementText = (this.aiRequirementText ? this.aiRequirementText + '\n\n' : '') + t
    },
    normalizeAiModules (list) {
      const allowed = ['simple', 'standard', 'medium', 'complex', 'extreme']
      if (!Array.isArray(list)) return []
      return list.map((m, mi) => {
        const items = (Array.isArray(m.items) ? m.items : []).map(it => {
          const cx = (it.complexity && allowed.includes(it.complexity)) ? it.complexity : 'standard'
          return {
            name: String(it.name || '').trim(),
            complexity: cx,
            quantity: Math.max(1, Number(it.quantity) || 1),
            excludedFromScale: false
          }
        }).filter(it => it.name)
        const dk = (m.deliverableKey && String(m.deliverableKey).trim()) ? String(m.deliverableKey).trim() : 'default'
        const dl = m.deliverableLabel != null ? String(m.deliverableLabel).trim() : ''
        const ts = m.techStack != null ? String(m.techStack).trim() : ''
        return {
          name: String(m.name || '').trim(),
          sortOrder: typeof m.sortOrder === 'number' ? m.sortOrder : mi,
          deliverableKey: dk,
          deliverableLabel: dl,
          techStack: ts,
          items: items.length ? items : [{ name: '', complexity: 'standard', quantity: 1, excludedFromScale: false }]
        }
      }).filter(m => m.name && m.items.some(it => it.name))
    },
    addAcceptanceTestCase () {
      const row = emptyAcceptanceTestCaseRow()
      const opts = this.quoteModuleNameOptions
      if (opts.length) row.module = opts[0]
      if (!Array.isArray(this.contractContext.acceptanceTestCases)) {
        this.$set(this.contractContext, 'acceptanceTestCases', [])
      }
      this.contractContext.acceptanceTestCases.push(row)
    },
    removeAcceptanceTestCase (ti) {
      if (!Array.isArray(this.contractContext.acceptanceTestCases)) return
      this.contractContext.acceptanceTestCases.splice(ti, 1)
    },
    /** 与 payload().aiRequirementText 对齐；追加模式下合并已持久化与当前输入框中的未提交片段 */
    buildAiModuleOriginalTextForAi () {
      if (this.aiMergeMode === 'append') {
        const p = (this.aiRequirementPersistedText || '').trim()
        const t = (this.aiRequirementText || '').trim()
        if (p && t) return p + '\n\n' + t
        return p || t
      }
      return (this.aiRequirementText || '').trim()
    },
    modulesPayloadForAi () {
      return this.modules.map((m, mi) => ({
        name: m.name,
        sortOrder: m.sortOrder != null ? m.sortOrder : mi,
        items: (m.items || []).filter(it => it.name && String(it.name).trim()).map(it => ({
          name: String(it.name).trim(),
          complexity: it.complexity || 'standard',
          quantity: Math.max(1, Number(it.quantity) || 1)
        }))
      })).filter(m => m.name && String(m.name).trim() && m.items.length)
    },
    async runAiAcceptanceTestCases () {
      const modules = this.modulesPayloadForAi()
      if (!modules.length) {
        this.aiAcceptanceOk = false
        this.aiAcceptanceMsg = this.$t('quote.aiAcceptanceNoModules')
        return
      }
      if (!this.projectId) {
        this.aiAcceptanceOk = false
        this.aiAcceptanceMsg = this.$t('quote.aiAcceptanceFail')
        return
      }

      this.aiAcceptanceParsing = true
      this.aiAcceptanceMsg = ''
      this.aiAcceptanceOk = false
      try {
        const body = {
          projectType: this.form.projectType,
          techStack: this.form.techStack,
          designType: this.form.designType,
          dataMigration: this.form.dataMigration,
          concurrency: this.form.concurrency,
          securityLevel: this.form.securityLevel,
          deployType: this.form.deployType,
          prdSummary: this.form.prdSummary || '',
          aiRequirementText: this.buildAiModuleOriginalTextForAi(),
          acceptanceCriteriaNote: (this.contractContext.acceptanceCriteriaNote || '').trim(),
          modules
        }

        // 1) 入队：返回 jobId（避免 nginx 504）
        const enqueueResp = await this.$http.post(`/admin/quote/projects/${this.projectId}/ai/acceptance-test-cases/jobs`, body)
        const jobId = enqueueResp && enqueueResp.data && enqueueResp.data.code === 0 && enqueueResp.data.data
          ? enqueueResp.data.data.jobId
          : null
        if (!jobId) {
          this.aiAcceptanceOk = false
          this.aiAcceptanceMsg = (enqueueResp && enqueueResp.data && enqueueResp.data.message) || this.$t('quote.aiAcceptanceFail')
          return
        }

        // 2) 轮询：直到成功/失败
        const jobBase = `/admin/quote/projects/${this.projectId}/ai/acceptance-test-cases/jobs/`
        const maxAttempts = 180
        const intervalMs = 1500
        for (let i = 0; i < maxAttempts; i++) {
          const sResp = await this.$http.get(jobBase + jobId)
          const payload = sResp && sResp.data && sResp.data.code === 0 ? sResp.data.data : null
          if (payload) {
            if (payload.status === 'success') {
              const rawList = Array.isArray(payload.acceptanceTestCases) ? payload.acceptanceTestCases : []
              const list = rawList.map(normalizeAcceptanceTestCaseRow)
                .filter(r => r.caseName && String(r.caseName).trim())
              if (!list.length) {
                this.aiAcceptanceOk = false
                this.aiAcceptanceMsg = this.$t('quote.aiAcceptanceNoResult')
                return
              }
              if (!Array.isArray(this.contractContext.acceptanceTestCases)) {
                this.$set(this.contractContext, 'acceptanceTestCases', [])
              }
              if (this.aiAcceptanceMergeMode === 'append') {
                this.contractContext.acceptanceTestCases = this.contractContext.acceptanceTestCases.concat(list)
              } else {
                this.contractContext.acceptanceTestCases = list
              }
              this.aiAcceptanceOk = true
              this.aiAcceptanceMsg = this.$t('quote.aiAcceptanceOk', { n: this.contractContext.acceptanceTestCases.length })
              return
            }
            if (payload.status === 'failed') {
              this.aiAcceptanceOk = false
              this.aiAcceptanceMsg = payload.errorMessage || this.$t('quote.aiAcceptanceFail')
              return
            }
          }
          await new Promise(resolve => setTimeout(resolve, intervalMs))
        }
        this.aiAcceptanceOk = false
        this.aiAcceptanceMsg = this.$t('quote.aiAcceptanceFail') + '（轮询超时）'
      } catch (e) {
        this.aiAcceptanceOk = false
        this.aiAcceptanceMsg = (e.response && e.response.data && e.response.data.message) || this.$t('quote.aiAcceptanceFail')
      } finally {
        this.aiAcceptanceParsing = false
      }
    },
    // ==================== Agent 智能引导 ====================
    async fetchAgentSessions () {
      const qid = this.quoteProjectIdForApi
      if (!qid) {
        this.activeAgentSession = null
        this.endedAgentSessions = []
        return
      }
      try {
        const resp = await this.$http.get(`/admin/agent/quote/projects/${qid}/agent-sessions`)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const items = resp.data.data.items || []
          this.activeAgentSession = items.find(s => s.status === 'active') || null
          this.endedAgentSessions = items.filter(s => s.status !== 'active')
        }
      } catch (e) { console.error('Failed to fetch agent sessions', e) }
    },
    buildAgentShareLink (publicToken) {
      if (!publicToken) return ''
      return window.location.origin + '/agent/' + encodeURIComponent(publicToken)
    },
    copyAgentShareLink () {
      const link = this.buildAgentShareLink(this.activeAgentSession && this.activeAgentSession.publicToken)
      if (!link) return
      const done = () => { this.agentLinkCopied = true; setTimeout(() => { this.agentLinkCopied = false }, 2000) }
      if (navigator.clipboard && window.isSecureContext) {
        navigator.clipboard.writeText(link).then(done).catch(() => this.fallbackCopyText(link, done))
      } else {
        this.fallbackCopyText(link, done)
      }
    },
    openAgentChat (publicToken) {
      window.open('/agent/' + encodeURIComponent(publicToken), '_blank')
    },
    async terminateAgentSession (sessionId) {
      if (!confirm('确定要终止此会话吗？Agent 将基于已有对话生成需求摘要。')) return
      try {
        const resp = await this.$http.post(`/admin/agent/sessions/${sessionId}/terminate`)
        if (resp.data && resp.data.code === 0) {
          alert('会话已终止')
          await this.fetchAgentSessions()
        } else {
          alert((resp.data && resp.data.message) || '操作失败')
        }
      } catch (e) { alert('操作失败') }
    },
    async applyAgentSummary (session) {
      if (session && session.summaryText) {
        this.aiRequirementText = session.summaryText
        this.moduleEntryMode = 'ai'
        alert('需求摘要已填充到 AI 录入文本框')
      }
    },
    viewHistorySession (session) {
      if (session && session.publicToken) {
        window.open('/agent/' + encodeURIComponent(session.publicToken), '_blank')
      }
    },
    async createAgentSession () {
      const qid = this.quoteProjectIdForApi
      if (!qid) {
        alert('请先保存报价项目（新建页需先保存以生成项目编号），再创建 Agent 会话。')
        return
      }
      const idsRaw = (this.agentBgSelectedAttachmentIds || []).map(id => Number(id)).filter(id => !Number.isNaN(id) && id > 0)
      if (idsRaw.length > 12) {
        alert('背景附件最多选择 12 个，请取消部分勾选')
        return
      }
      this.agentCreating = true
      try {
        const body = {}
        const text = (this.agentBgText || '').trim()
        if (text) {
          body.backgroundTexts = [{ label: '沟通记录', content: text }]
        }
        // 仅在已绑定协作项目时才传附件 ID
        if (idsRaw.length && this.agentBgCollabProjectId) {
          body.backgroundAttachmentIds = idsRaw
        }
        const resp = await this.$http.post(`/admin/agent/quote/projects/${qid}/agent-sessions`, body)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.showCreateAgentModal = false
          this.agentBgText = ''
          this.agentBgSelectedAttachmentIds = []
          await this.fetchAgentSessions()
          await this.loadProject(qid)
        } else {
          alert((resp.data && resp.data.message) || '创建失败')
        }
      } catch (e) { alert('创建失败，请稍后重试') }
      finally { this.agentCreating = false }
    },
    async loadAgentBackgroundAttachments () {
      const qid = this.quoteProjectIdForApi
      if (!qid) return
      this.agentBgAttachLoading = true
      this.agentBgAttachError = ''
      try {
        const resp = await this.$http.get(`/admin/agent/quote/projects/${qid}/agent-background-attachments`)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const d = resp.data.data
          this.agentBgCollabProjectId = d.collabProjectId != null ? d.collabProjectId : null
          this.agentBgAvailableAttachments = Array.isArray(d.items) ? d.items : []
        } else {
          this.agentBgCollabProjectId = null
          this.agentBgAvailableAttachments = []
          this.agentBgAttachError = (resp.data && resp.data.message) || '无法加载附件列表'
        }
      } catch (e) {
        const msg = (e.response && e.response.data && e.response.data.message) || ''
        this.agentBgCollabProjectId = null
        this.agentBgAvailableAttachments = []
        this.agentBgAttachError = msg || '无法加载附件列表'
      } finally {
        this.agentBgAttachLoading = false
      }
    },
    formatAgentBgSize (n) {
      const b = Number(n)
      if (!Number.isFinite(b) || b < 0) return ''
      if (b < 1024) return b + ' B'
      if (b < 1024 * 1024) return (b / 1024).toFixed(1) + ' KB'
      return (b / (1024 * 1024)).toFixed(1) + ' MB'
    },
    async onAgentBgFileSelected (e) {
      const input = e && e.target
      const file = input && input.files && input.files[0]
      const qid = this.quoteProjectIdForApi
      if (!file || !qid) return
      this.agentBgUploading = true
      this.agentBgAttachError = ''
      try {
        const fd = new FormData()
        fd.append('file', file)
        const resp = await this.$http.post(
          `/admin/agent/quote/projects/${qid}/agent-background-attachments`,
          fd,
          { headers: { 'Content-Type': 'multipart/form-data' } }
        )
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          const row = resp.data.data
          if (row.collabProjectId != null) this.agentBgCollabProjectId = row.collabProjectId
          const item = {
            id: row.id,
            fileName: row.fileName || 'file',
            fileSize: row.fileSize,
            createdAt: row.createdAt,
            isImage: row.isImage
          }
          const rest = this.agentBgAvailableAttachments.filter(a => a.id !== item.id)
          this.agentBgAvailableAttachments = [item, ...rest]
          const s = new Set((this.agentBgSelectedAttachmentIds || []).map(Number))
          s.add(Number(item.id))
          this.agentBgSelectedAttachmentIds = Array.from(s)
        } else {
          this.agentBgAttachError = (resp.data && resp.data.message) || '上传失败'
        }
      } catch (err) {
        this.agentBgAttachError = (err.response && err.response.data && err.response.data.message) || '上传失败'
      } finally {
        this.agentBgUploading = false
        if (input) input.value = ''
      }
    },
    formatDate (d) {
      if (!d) return ''
      return String(d).slice(0, 16).replace('T', ' ')
    },
    async runAiParseModules () {
      const text = (this.aiRequirementText || '').trim()
      if (!text) {
        this.aiModuleOk = false
        this.aiModuleMsg = this.$t('quote.aiModuleEmpty')
        return
      }
      this.aiModuleParsing = true
      this.aiModuleMsg = ''
      this.aiModuleOk = false
      try {
        const body = {
          requirementText: text,
          projectType: this.form.projectType,
          techStack: this.form.techStack,
          designType: this.form.designType,
          dataMigration: this.form.dataMigration,
          concurrency: this.form.concurrency,
          securityLevel: this.form.securityLevel,
          deployType: this.form.deployType,
          prdSummary: this.form.prdSummary || '',
          multiDeliverableMode: this.isSolutionMode ? true : !!this.aiMultiDeliverableMode
        }
        if (this.isSolutionMode) {
          body.deliverableHints = this.buildDeliverableHintsForAi()
        }
        const resp = await this.$http.post('/admin/quote/ai/parse-modules', body)
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.modules) {
          const normalized = this.normalizeAiModules(resp.data.data.modules)
          if (!normalized.length) {
            this.aiModuleOk = false
            this.aiModuleMsg = this.$t('quote.aiModuleNoResult')
            return
          }
          if (this.aiMergeMode === 'append') {
            // append：把“新增输入”追加到已持久化原文后面；并且执行后不展示历史原文（textarea 清空）
            const base = (this.aiRequirementPersistedText || '').trim()
            const combined = base ? (base + '\n\n' + text) : text
            this.aiRequirementPersistedText = combined.trim()
            this.aiRequirementText = ''
            const baseModules = this.modules.filter(m => (m.name && String(m.name).trim()) || (m.items || []).some(it => it.name && String(it.name).trim()))
            this.modules = baseModules.concat(normalized)
          } else {
            // replace：直接用当前 textarea 作为新的完整原文
            this.aiRequirementPersistedText = text
            this.modules = normalized
          }
          this.aiModuleOk = true
          this.aiModuleMsg = this.$t('quote.aiModuleOk')
          this.moduleEntryMode = 'manual'
        } else {
          this.aiModuleOk = false
          this.aiModuleMsg = (resp.data && resp.data.message) || this.$t('quote.aiModuleFail')
        }
      } catch (e) {
        this.aiModuleOk = false
        this.aiModuleMsg = (e.response && e.response.data && e.response.data.message) || this.$t('quote.aiModuleFail')
      } finally {
        this.aiModuleParsing = false
      }
    },
    addModule () {
      this.addModuleToDefaultDeliverable()
    },
    formatDeliverableHeadTitle (dg) {
      if (!dg) return ''
      const lab = (dg.label || '').trim()
      if (lab) return lab
      const k = String(dg.key || 'default').trim()
      if (!this.isSolutionMode && k === 'default') return '模块列表'
      return k === 'default' ? '整单（默认）' : k
    },
    showDeliverableGroupMeta (dg) {
      if (this.isSolutionMode) return true
      const k = dg && dg.key != null ? String(dg.key).trim() : 'default'
      return k !== 'default'
    },
    showDeliverableSubtotal () {
      return this.isSolutionMode
    },
    techStackForDeliverableGroup (key) {
      const kk = (key != null && String(key).trim()) ? String(key).trim() : 'default'
      for (const m of this.modules || []) {
        const mk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (mk === kk) {
          const ts = m.techStack != null ? String(m.techStack).trim() : ''
          return ts || this.form.techStack || 'vue_node'
        }
      }
      return this.form.techStack || 'vue_node'
    },
    syncTechStackForGroup (key, val) {
      const kk = (key != null && String(key).trim()) ? String(key).trim() : 'default'
      for (const m of this.modules) {
        const mk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (mk === kk) {
          m.techStack = val
        }
      }
    },
    goSolutionWizard () {
      this.$router.push({ path: '/quote/solution-wizard' })
    },
    applyWizardPayload () {
      try {
        const raw = sessionStorage.getItem('quote_solution_payload')
        if (!raw) return
        const p = JSON.parse(raw)
        sessionStorage.removeItem('quote_solution_payload')
        if (p.form) {
          if (p.form.name) this.form.name = p.form.name
          if (p.form.projectType) this.form.projectType = p.form.projectType
          if (p.form.techStack) this.form.techStack = p.form.techStack
          if (p.form.quoteKind) this.form.quoteKind = p.form.quoteKind
          if (p.form.prdSummary != null) this.form.prdSummary = p.form.prdSummary
        }
        if (p.aiRequirementText) {
          this.aiRequirementText = p.aiRequirementText
          this.aiRequirementPersistedText = p.aiRequirementText
        }
        if (p.modules && p.modules.length) {
          this.modules = p.modules
        }
        // 从向导进入时，自动触发 AI 解析功能清单（带入交付物 hints）
        if (p.autoAiParseModules && this.aiRequirementText) {
          this.moduleEntryMode = 'ai'
          this.$nextTick(() => {
            this.runAiParseModules()
          })
        }
      } catch (e) {
        void e
      }
    },
    buildDeliverableHintsForAi () {
      const hints = []
      const seen = new Set()
      for (const m of this.modules || []) {
        const dk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (seen.has(dk)) continue
        seen.add(dk)
        hints.push({
          deliverableKey: dk,
          deliverableLabel: (m.deliverableLabel && String(m.deliverableLabel).trim()) ? String(m.deliverableLabel).trim() : null,
          techStack: (m.techStack && String(m.techStack).trim()) ? String(m.techStack).trim() : (this.form.techStack || null)
        })
      }
      return hints
    },
    deliverableLabelForGroup (key) {
      const kk = (key != null && String(key).trim()) ? String(key).trim() : 'default'
      for (const m of this.modules || []) {
        const mk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (mk === kk) {
          return m.deliverableLabel != null ? String(m.deliverableLabel) : ''
        }
      }
      return ''
    },
    syncDeliverableKey (oldKey, newVal) {
      const raw = newVal != null ? String(newVal).trim() : ''
      const nk = raw ? raw.toLowerCase().replace(/[^a-z0-9_-]/g, '_').replace(/_+/g, '_').replace(/^_|_$/g, '') || 'part' : 'default'
      const ok = (oldKey != null && String(oldKey).trim()) ? String(oldKey).trim() : 'default'
      if (nk === ok) return
      for (const m of this.modules) {
        const k = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (k === ok) {
          m.deliverableKey = nk
        }
      }
    },
    syncDeliverableLabel (key, v) {
      const kk = (key != null && String(key).trim()) ? String(key).trim() : 'default'
      const label = v != null ? String(v).trim() : ''
      for (const m of this.modules) {
        const mk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (mk === kk) {
          m.deliverableLabel = label
        }
      }
    },
    addModuleInGroup (gIdx) {
      const dg = this.deliverableGroups[gIdx]
      if (!dg || !dg.modules.length) return
      const sample = dg.modules[0]
      const row = emptyModule()
      row.deliverableKey = (sample.deliverableKey && String(sample.deliverableKey).trim()) || 'default'
      row.deliverableLabel = sample.deliverableLabel != null ? String(sample.deliverableLabel) : ''
      row.techStack = sample.techStack != null ? String(sample.techStack) : ''
      const lastIdx = dg.indices[dg.indices.length - 1]
      this.modules.splice(lastIdx + 1, 0, row)
    },
    addModuleToDefaultDeliverable () {
      const row = emptyModule()
      let last = -1
      for (let i = 0; i < this.modules.length; i++) {
        const k = (this.modules[i].deliverableKey && String(this.modules[i].deliverableKey).trim()) || 'default'
        if (k === 'default') last = i
      }
      if (last >= 0) {
        this.modules.splice(last + 1, 0, row)
      } else {
        this.modules.push(row)
      }
    },
    addDeliverableGroup () {
      let n = 2
      let key = 'deliverable_2'
      while (this.modules.some(m => ((m.deliverableKey && String(m.deliverableKey).trim()) || 'default') === key)) {
        n++
        key = 'deliverable_' + n
      }
      const row = emptyModule()
      row.deliverableKey = key
      row.deliverableLabel = '新交付物'
      row.techStack = this.form.techStack || ''
      this.modules.push(row)
    },
    canRemoveDeliverableGroup (gIdx) {
      const dg = this.deliverableGroups[gIdx]
      if (!dg) return false
      return this.modules.length > dg.modules.length
    },
    removeDeliverableGroup (gIdx) {
      if (!this.canRemoveDeliverableGroup(gIdx)) return
      const dg = this.deliverableGroups[gIdx]
      const ids = [...dg.indices].sort((a, b) => b - a)
      for (const i of ids) {
        this.modules.splice(i, 1)
      }
    },
    deliverableSubtotalFmt (key) {
      const kk = (key != null && String(key).trim()) ? String(key).trim() : 'default'
      let sum = 0
      let any = false
      for (const m of this.modules || []) {
        const mk = (m.deliverableKey && String(m.deliverableKey).trim()) || 'default'
        if (mk !== kk) continue
        for (const it of m.items || []) {
          const a = it.linePriceAdjusted != null ? Number(it.linePriceAdjusted) : (it.linePriceSnap != null ? Number(it.linePriceSnap) : NaN)
          if (Number.isFinite(a)) {
            sum += a
            any = true
          }
        }
      }
      if (!any) return '—'
      return '¥' + sum.toFixed(2)
    },
    removeModule (mi) {
      if (this.modules.length <= 1) return
      this.modules.splice(mi, 1)
    },
    addItem (mi) {
      // #5 修复：新增 item 补充 linePriceSnap/linePriceAdjusted 字段，与后端返回格式一致
      this.modules[mi].items.push({ name: '', complexity: 'standard', quantity: 1, excludedFromScale: false, linePriceSnap: undefined, linePriceAdjusted: undefined })
    },
    formatLineAmt (it) {
      const a = it.linePriceAdjusted != null ? it.linePriceAdjusted : it.linePriceSnap
      if (a == null || a === '') return '—'
      const s = it.linePriceSnap != null ? it.linePriceSnap : a
      if (it.excludedFromScale || Number(a) === Number(s)) return '¥' + a
      return '¥' + a + '（基线 ¥' + s + '）'
    },
    async runPriceAdjust () {
      const pid = this.projectId || (this.$route.params.id !== 'new' ? Number(this.$route.params.id) : null)
      if (!pid) {
        alert('请先保存项目')
        return
      }
      if (this.calculating) {
        alert('正在计算报价中，请稍后再调价')
        return
      }
      const tgt = this.priceAdjustTarget
      const fac = this.priceAdjustFactor
      if ((tgt == null || tgt === '' || Number(tgt) <= 0) && (fac == null || fac === '' || Number(fac) <= 0)) {
        alert('请填写目标总价或系数')
        return
      }
      this.priceAdjusting = true
      try {
        const body = {}
        if (tgt != null && tgt !== '' && Number(tgt) > 0) body.targetAmount = Number(tgt)
        if ((!body.targetAmount) && fac != null && fac !== '' && Number(fac) > 0) body.scaleFactor = Number(fac)
        const note = (this.priceAdjustNote || '').trim()
        if (note) body.note = note
        const resp = await this.$http.post('/admin/quote/projects/' + pid + '/price-adjust', body)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.applyCalcResultFromApi(resp.data.data)
          await this.refreshQuotePricing(pid)
          this.outputRegenAck = {}
          this.$nextTick(() => this.scrollToCalcResult())
        } else {
          alert((resp.data && resp.data.message) || '调价失败')
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || '调价失败')
      } finally {
        this.priceAdjusting = false
      }
    },
    async saveCustomDuration () {
      if (!this.calcResult || !this.calcResult.id) return
      const days = Number(this.customEstimatedDurationDays)
      if (!Number.isFinite(days) || days <= 0) {
        alert(this.$t('quote.durationInvalid'))
        return
      }
      this.durationSaving = true
      try {
        const resp = await this.$http.patch('/admin/quote/results/' + this.calcResult.id + '/duration', {
          estimatedDurationDays: days
        })
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.applyCalcResultFromApi(resp.data.data)
        } else {
          alert((resp.data && resp.data.message) || this.$t('quote.durationSaveFail'))
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.durationSaveFail'))
      } finally {
        this.durationSaving = false
      }
    },
    removeItem (mi, ii) {
      if (this.modules[mi].items.length <= 1) return
      this.modules[mi].items.splice(ii, 1)
    },
    async runCalculate () {
      let pid = this.projectId || (this.$route.params.id !== 'new' ? Number(this.$route.params.id) : null)
      if (!pid) {
        await this.saveProject()
        pid = this.projectId || (this.$route.params.id !== 'new' ? Number(this.$route.params.id) : null)
      }
      if (!pid) {
        alert('请先填写项目名称并保存')
        return
      }
      this.projectId = pid
      this.calculating = true
      // #2 修复：互斥锁，防止与调价并发
      if (this.priceAdjusting) {
        alert('正在调价中，请稍后再计算')
        this.calculating = false
        return
      }
      try {
        const body = {
          riskKeys: this.selectedRisks,
          urgencyRush: this.urgencyRush,
          priceConfigId: this.priceConfigId,
          durationCoefficientOverride: this.durationCoefficientOverride,
          auditChecklist: { ...this.audit }
        }
        this.$http.post('/admin/ops/events/component-click', {
          componentKey: 'hub_quote',
          coreApiKey: 'quote_calculate'
        }).catch(() => {})
        const resp = await this.$http.post('/admin/quote/projects/' + pid + '/calculate', body)
        if (resp.data && resp.data.code === 0 && resp.data.data) {
          this.applyCalcResultFromApi(resp.data.data)
          await this.refreshQuotePricing(pid)
          this.outputRegenAck = {}
          await this.loadContractIfAny()
          this.$nextTick(() => this.scrollToCalcResult())
        } else {
          alert((resp.data && resp.data.message) || '计算失败')
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || '计算失败')
      } finally {
        this.calculating = false
      }
    },
    async downloadQuote () {
      if (!this.projectId || !this.calcResult) return
      try {
        const resp = await this.$http.post('/admin/quote/projects/' + this.projectId + '/quote-doc', {
          quoteResultId: this.calcResult.id
        })
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const a = document.createElement('a')
          a.href = URL.createObjectURL(blob)
          a.download = resp.data.data.filename || 'quote.html'
          a.click()
          URL.revokeObjectURL(a.href)
          await this.syncArtifactReadyFromServer()
          this.touchPriceRegenAck('quote')
        }
      } catch (e) {
        alert('生成失败')
      }
    },
    async previewQuoteHtml () {
      if (!this.projectId || !this.calcResult) return
      try {
        const resp = await this.$http.post('/admin/quote/projects/' + this.projectId + '/quote-doc', {
          quoteResultId: this.calcResult.id
        })
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const u = URL.createObjectURL(blob)
          window.open(u, '_blank', 'noopener')
          setTimeout(() => URL.revokeObjectURL(u), 120000)
          await this.syncArtifactReadyFromServer()
          this.touchPriceRegenAck('quote')
        }
      } catch (e) {
        alert('生成失败')
      }
    },
    async downloadBinaryGet (path, defaultFilename, artifactKey) {
      try {
        const resp = await this.$http.get(path, {
          params: { quoteResultId: this.calcResult.id },
          responseType: 'blob'
        })
        const blob = resp.data
        const a = document.createElement('a')
        a.href = URL.createObjectURL(blob)
        a.download = defaultFilename
        a.click()
        URL.revokeObjectURL(a.href)
        if (artifactKey) this.markArtifactReady(artifactKey)
        if (artifactKey === 'attFunction' || artifactKey === 'attAcceptance' || artifactKey === 'attMilestones') {
          this.touchPriceRegenAck(artifactKey)
        }
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.exportFail'))
      }
    },
    async previewQuotePdf () {
      if (!this.projectId || !this.calcResult) return
      try {
        const resp = await this.$http.get('/admin/quote/projects/' + this.projectId + '/quote-doc.pdf', {
          params: { quoteResultId: this.calcResult.id },
          responseType: 'blob'
        })
        const u = URL.createObjectURL(resp.data)
        window.open(u, '_blank', 'noopener')
        setTimeout(() => URL.revokeObjectURL(u), 120000)
        await this.syncArtifactReadyFromServer()
        this.touchPriceRegenAck('quote')
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.exportFail'))
      }
    },
    async downloadQuotePdf () {
      if (!this.projectId || !this.calcResult) return
      await this.downloadBinaryGet(
        '/admin/quote/projects/' + this.projectId + '/quote-doc.pdf',
        'quote-' + this.projectId + '.pdf',
        null
      )
      await this.syncArtifactReadyFromServer()
      this.touchPriceRegenAck('quote')
    },
    async downloadQuoteDocx () {
      if (!this.projectId || !this.calcResult) return
      await this.downloadBinaryGet(
        '/admin/quote/projects/' + this.projectId + '/quote-doc.docx',
        'quote-' + this.projectId + '.docx',
        null
      )
      await this.syncArtifactReadyFromServer()
      this.touchPriceRegenAck('quote')
    },
    previewSelectedQuoteDoc () {
      if (this.quoteDocType === 'quoteHtml') return this.previewQuoteHtml()
      if (this.quoteDocType === 'quotePdf') return this.previewQuotePdf()
      return null
    },
    downloadSelectedQuoteDoc () {
      if (this.quoteDocType === 'quoteHtml') return this.downloadQuote()
      if (this.quoteDocType === 'quotePdf') return this.downloadQuotePdf()
      if (this.quoteDocType === 'quoteDocx') return this.downloadQuoteDocx()
      return null
    },
    previewSelectedContractDoc () {
      if (this.contractDocType === 'contractHtml') return this.previewContractHtml()
      if (this.contractDocType === 'contractPdf') return this.previewContractPdf()
      return null
    },
    downloadSelectedContractDoc () {
      if (this.contractDocType === 'contractHtml') return this.exportContractFile()
      if (this.contractDocType === 'contractPdf') return this.exportContractPdf()
      if (this.contractDocType === 'contractDocx') return this.exportContractDocx()
      return null
    },
    addPaymentPhase () {
      this.contractContext.paymentPlan.push({ phaseName: '', percent: 0, triggerNote: '' })
    },
    removePaymentPhase (pi) {
      if (this.contractContext.paymentPlan.length <= 1) return
      this.contractContext.paymentPlan.splice(pi, 1)
    },
    toggleDeliverable (key, ev) {
      const arr = this.contractContext.deliverables
      if (ev.target.checked) {
        if (!arr.includes(key)) arr.push(key)
      } else {
        const i = arr.indexOf(key)
        if (i >= 0) arr.splice(i, 1)
      }
    },
    addMilestone () {
      this.contractContext.milestones.push({ name: '', offsetDays: 0, note: '' })
    },
    removeMilestone (mi) {
      if (this.contractContext.milestones.length <= 1) return
      this.contractContext.milestones.splice(mi, 1)
    },
    async downloadAttachmentHtml (url, fallbackName, artifactKey) {
      if (!this.projectId) return
      try {
        const resp = await this.$http.post(url)
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const a = document.createElement('a')
          a.href = URL.createObjectURL(blob)
          a.download = resp.data.data.filename || fallbackName
          a.click()
          URL.revokeObjectURL(a.href)
          if (artifactKey) this.markArtifactReady(artifactKey)
          if (artifactKey === 'attFunction' || artifactKey === 'attAcceptance' || artifactKey === 'attMilestones') {
            this.touchPriceRegenAck(artifactKey)
          }
        } else {
          alert(this.$t('quote.attachmentFail'))
        }
      } catch (e) {
        alert(this.$t('quote.attachmentFail'))
      }
    },
    async previewAttachmentHtml (url, artifactKey) {
      if (!this.projectId) return
      try {
        const resp = await this.$http.post(url)
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const u = URL.createObjectURL(blob)
          window.open(u, '_blank', 'noopener')
          setTimeout(() => URL.revokeObjectURL(u), 120000)
          if (artifactKey) this.markArtifactReady(artifactKey)
          if (artifactKey === 'attFunction' || artifactKey === 'attAcceptance' || artifactKey === 'attMilestones') {
            this.touchPriceRegenAck(artifactKey)
          }
        } else {
          alert(this.$t('quote.attachmentFail'))
        }
      } catch (e) {
        alert(this.$t('quote.attachmentFail'))
      }
    },
    async previewAttachmentBinary (url, artifactKey) {
      if (!this.projectId) return
      try {
        const resp = await this.$http.get(url, { responseType: 'blob' })
        const blob = resp.data
        const u = URL.createObjectURL(blob)
        window.open(u, '_blank', 'noopener')
        setTimeout(() => URL.revokeObjectURL(u), 120000)
        if (artifactKey) this.markArtifactReady(artifactKey)
        if (artifactKey === 'attFunction' || artifactKey === 'attAcceptance' || artifactKey === 'attMilestones') {
          this.touchPriceRegenAck(artifactKey)
        }
      } catch (e) {
        alert(this.$t('quote.attachmentFail'))
      }
    },
    async downloadAttachmentBinary (url, filename, artifactKey) {
      if (!this.projectId) return
      try {
        const resp = await this.$http.get(url, { responseType: 'blob' })
        const blob = resp.data
        const a = document.createElement('a')
        a.href = URL.createObjectURL(blob)
        a.download = filename || 'attachment.bin'
        a.click()
        URL.revokeObjectURL(a.href)
        if (artifactKey) this.markArtifactReady(artifactKey)
        if (artifactKey === 'attFunction' || artifactKey === 'attAcceptance' || artifactKey === 'attMilestones') {
          this.touchPriceRegenAck(artifactKey)
        }
      } catch (e) {
        alert(this.$t('quote.attachmentFail'))
      }
    },
    downloadAttachmentFunctionList () {
      this.downloadAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list', 'attachment-1.html', 'attFunction')
    },
    previewAttachmentFunctionList () {
      this.previewAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list', 'attFunction')
    },
    downloadAttachmentMilestones () {
      this.downloadAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones', 'attachment-3.html', 'attMilestones')
    },
    previewAttachmentMilestones () {
      this.previewAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones', 'attMilestones')
    },
    downloadAttachmentAcceptance () {
      this.downloadAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance', 'attachment-2.html', 'attAcceptance')
    },
    previewAttachmentAcceptance () {
      this.previewAttachmentHtml('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance', 'attAcceptance')
    },
    previewAttachmentFunctionListPdf () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list.pdf', 'attFunction')
    },
    previewAttachmentFunctionListDocx () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list.docx', 'attFunction')
    },
    downloadAttachmentFunctionListPdf () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list.pdf', 'attachment-1-function-list-' + this.projectId + '.pdf', 'attFunction')
    },
    downloadAttachmentFunctionListDocx () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/function-list.docx', 'attachment-1-function-list-' + this.projectId + '.docx', 'attFunction')
    },
    previewAttachmentAcceptancePdf () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance.pdf', 'attAcceptance')
    },
    previewAttachmentAcceptanceDocx () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance.docx', 'attAcceptance')
    },
    downloadAttachmentAcceptancePdf () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance.pdf', 'attachment-2-acceptance-' + this.projectId + '.pdf', 'attAcceptance')
    },
    downloadAttachmentAcceptanceDocx () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/acceptance.docx', 'attachment-2-acceptance-' + this.projectId + '.docx', 'attAcceptance')
    },
    previewAttachmentMilestonesPdf () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones.pdf', 'attMilestones')
    },
    previewAttachmentMilestonesDocx () {
      this.previewAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones.docx', 'attMilestones')
    },
    downloadAttachmentMilestonesPdf () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones.pdf', 'attachment-3-milestones-' + this.projectId + '.pdf', 'attMilestones')
    },
    downloadAttachmentMilestonesDocx () {
      this.downloadAttachmentBinary('/admin/quote/projects/' + this.projectId + '/contract-attachments/milestones.docx', 'attachment-3-milestones-' + this.projectId + '.docx', 'attMilestones')
    },
    previewSelectedAttachmentFunctionDoc () {
      if (this.attFunctionDocType === 'html') return this.previewAttachmentFunctionList()
      if (this.attFunctionDocType === 'pdf') return this.previewAttachmentFunctionListPdf()
      if (this.attFunctionDocType === 'docx') return this.previewAttachmentFunctionListDocx()
    },
    downloadSelectedAttachmentFunctionDoc () {
      if (this.attFunctionDocType === 'html') return this.downloadAttachmentFunctionList()
      if (this.attFunctionDocType === 'pdf') return this.downloadAttachmentFunctionListPdf()
      if (this.attFunctionDocType === 'docx') return this.downloadAttachmentFunctionListDocx()
    },
    previewSelectedAttachmentAcceptanceDoc () {
      if (this.attAcceptanceDocType === 'html') return this.previewAttachmentAcceptance()
      if (this.attAcceptanceDocType === 'pdf') return this.previewAttachmentAcceptancePdf()
      if (this.attAcceptanceDocType === 'docx') return this.previewAttachmentAcceptanceDocx()
    },
    downloadSelectedAttachmentAcceptanceDoc () {
      if (this.attAcceptanceDocType === 'html') return this.downloadAttachmentAcceptance()
      if (this.attAcceptanceDocType === 'pdf') return this.downloadAttachmentAcceptancePdf()
      if (this.attAcceptanceDocType === 'docx') return this.downloadAttachmentAcceptanceDocx()
    },
    previewSelectedAttachmentMilestonesDoc () {
      if (this.attMilestonesDocType === 'html') return this.previewAttachmentMilestones()
      if (this.attMilestonesDocType === 'pdf') return this.previewAttachmentMilestonesPdf()
      if (this.attMilestonesDocType === 'docx') return this.previewAttachmentMilestonesDocx()
    },
    downloadSelectedAttachmentMilestonesDoc () {
      if (this.attMilestonesDocType === 'html') return this.downloadAttachmentMilestones()
      if (this.attMilestonesDocType === 'pdf') return this.downloadAttachmentMilestonesPdf()
      if (this.attMilestonesDocType === 'docx') return this.downloadAttachmentMilestonesDocx()
    },
    async runGenContract () {
      if (!this.calcResult || !this.calcResult.id) return
      this.contractGenLoading = true
      this.contractMsg = ''
      try {
        // 1) 入队：返回 jobId（避免 nginx 504）
        const enqueueResp = await this.$http.post(`/admin/quote/results/${this.calcResult.id}/contract/generate/jobs`, {
          clientName: this.contract.clientName,
          companyName: this.contract.companyName,
          templateType: this.contract.templateType
        })
        const jobId = enqueueResp && enqueueResp.data && enqueueResp.data.code === 0 && enqueueResp.data.data
          ? enqueueResp.data.data.jobId
          : null
        if (!jobId) {
          this.contractOk = false
          this.contractMsg = (enqueueResp && enqueueResp.data && enqueueResp.data.message) || '失败'
          return
        }

        // 2) 轮询：直到成功/失败
        const jobBase = `/admin/quote/results/${this.calcResult.id}/contract/generate/jobs/`
        const maxAttempts = 180
        const intervalMs = 1500
        for (let i = 0; i < maxAttempts; i++) {
          const sResp = await this.$http.get(jobBase + jobId)
          const payload = sResp && sResp.data && sResp.data.code === 0 ? sResp.data.data : null
          if (payload) {
            if (payload.status === 'success') {
              this.contract.editedContent = payload.editedContent || ''
              this.contractOk = true
              this.contractMsg = '已生成'
              this.markArtifactReady('contractAi')
              this.touchPriceRegenAck('contract')
              return
            }
            if (payload.status === 'failed') {
              this.contractOk = false
              this.contractMsg = payload.errorMessage || '失败'
              return
            }
          }
          await new Promise(resolve => setTimeout(resolve, intervalMs))
        }
        this.contractOk = false
        this.contractMsg = '失败（轮询超时）'
      } catch (e) {
        this.contractOk = false
        this.contractMsg = (e.response && e.response.data && e.response.data.message) || '失败'
      } finally {
        this.contractGenLoading = false
      }
    },
    async saveContractBody () {
      if (!this.calcResult || !this.calcResult.id) return
      this.contractMsg = ''
      try {
        const resp = await this.$http.put('/admin/quote/results/' + this.calcResult.id + '/contract', {
          editedContent: this.contract.editedContent
        })
        if (resp.data && resp.data.code === 0) {
          this.contractOk = true
          this.contractMsg = '已保存'
          this.markArtifactReady('contractBodySaved')
          this.touchPriceRegenAck('contract')
        } else {
          this.contractOk = false
          this.contractMsg = (resp.data && resp.data.message) || '失败'
        }
      } catch (e) {
        this.contractOk = false
        this.contractMsg = '失败'
      }
    },
    async previewContractHtml () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.post('/admin/quote/results/' + this.calcResult.id + '/contract/export')
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const u = URL.createObjectURL(blob)
          window.open(u, '_blank', 'noopener')
          setTimeout(() => URL.revokeObjectURL(u), 120000)
          await this.syncArtifactReadyFromServer()
          this.touchPriceRegenAck('contract')
        }
      } catch (e) {
        alert('导出失败')
      }
    },
    async exportContractFile () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.post('/admin/quote/results/' + this.calcResult.id + '/contract/export')
        if (resp.data && resp.data.code === 0 && resp.data.data && resp.data.data.html) {
          const blob = new Blob([resp.data.data.html], { type: 'text/html;charset=utf-8' })
          const a = document.createElement('a')
          a.href = URL.createObjectURL(blob)
          a.download = resp.data.data.filename || 'contract.html'
          a.click()
          URL.revokeObjectURL(a.href)
          await this.syncArtifactReadyFromServer()
          this.touchPriceRegenAck('contract')
        }
      } catch (e) {
        alert('导出失败')
      }
    },
    async previewContractPdf () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.get('/admin/quote/results/' + this.calcResult.id + '/contract.pdf', {
          responseType: 'blob'
        })
        const u = URL.createObjectURL(resp.data)
        window.open(u, '_blank', 'noopener')
        setTimeout(() => URL.revokeObjectURL(u), 120000)
        await this.syncArtifactReadyFromServer()
        this.touchPriceRegenAck('contract')
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.exportFail'))
      }
    },
    async exportContractPdf () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.get('/admin/quote/results/' + this.calcResult.id + '/contract.pdf', {
          responseType: 'blob'
        })
        const blob = resp.data
        const a = document.createElement('a')
        a.href = URL.createObjectURL(blob)
        a.download = 'contract-' + this.calcResult.id + '.pdf'
        a.click()
        URL.revokeObjectURL(a.href)
        await this.syncArtifactReadyFromServer()
        this.touchPriceRegenAck('contract')
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.exportFail'))
      }
    },
    async exportContractDocx () {
      if (!this.calcResult || !this.calcResult.id) return
      try {
        const resp = await this.$http.get('/admin/quote/results/' + this.calcResult.id + '/contract.docx', {
          responseType: 'blob'
        })
        const blob = resp.data
        const a = document.createElement('a')
        a.href = URL.createObjectURL(blob)
        a.download = 'contract-' + this.calcResult.id + '.docx'
        a.click()
        URL.revokeObjectURL(a.href)
        await this.syncArtifactReadyFromServer()
        this.touchPriceRegenAck('contract')
      } catch (e) {
        alert((e.response && e.response.data && e.response.data.message) || this.$t('quote.exportFail'))
      }
    }
  }
}
</script>

<style scoped>
/* ============================================================
   QuoteProjectView — Refactored Scoped Styles
   Uses design tokens from theme.css for consistency.
   ============================================================ */

/* --- Page Shell --- */
.quote-project-page {
  width: 100%;
  max-width: none;
  margin: 0;
  padding: clamp(var(--space-lg), 2vw, var(--space-xl)) clamp(var(--space-lg), 3vw, 40px);
  padding-bottom: clamp(88px, 12vh, 120px);
  box-sizing: border-box;
  color: var(--text-primary);
  background: var(--bg-page);
}

/* --- Page Header --- */
.page-head h1 {
  margin: 10px 0 20px;
  font-size: clamp(1.5rem, 2vw, 1.85rem);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  letter-spacing: -0.02em;
}
.head-links {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 14px;
  margin-bottom: 6px;
}
.head-sep {
  color: var(--text-tertiary);
  font-size: var(--font-size-md);
  user-select: none;
}
.head-link-inline {
  font-size: var(--font-size-md);
  color: var(--text-link);
  text-decoration: none;
  font-weight: var(--font-weight-medium);
  transition: var(--transition-fast);
}
.head-link-inline:hover {
  text-decoration: underline;
  color: var(--text-link-hover);
}
.solution-hero-text {
  margin: 0 0 18px;
  padding: 12px 14px;
  font-size: var(--font-size-md);
  line-height: 1.55;
  color: var(--text-secondary);
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.08), rgba(59, 130, 246, 0.06));
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-md);
}
.solution-hero-text--muted {
  background: var(--bg-hover);
  font-size: var(--font-size-sm);
}
.solution-modules-card h2 {
  margin-bottom: 8px;
}
.solution-scope-lead {
  margin: 0 0 16px;
  font-size: var(--font-size-sm);
  line-height: 1.5;
  color: var(--text-secondary);
}
.deliverable-group {
  margin-bottom: 20px;
  padding: 14px 16px;
  background: var(--bg-card);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-md);
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
}
.deliverable-group__head {
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px dashed var(--border-primary);
}
.deliverable-group__title {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 12px;
  margin-bottom: 10px;
}
.deliverable-group__badge {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--brand-blue);
  background: rgba(59, 130, 246, 0.12);
  padding: 3px 8px;
  border-radius: 4px;
}
.deliverable-group__key-label {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}
.deliverable-group__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 10px 14px;
}
.deliverable-inline {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary);
}
.deliverable-inline .inp.narrow {
  max-width: 140px;
}
.module-block--nested {
  margin-bottom: 12px;
  background: var(--bg-hover);
  border-style: dashed;
}
.module-block__tag {
  font-size: 11px;
  font-weight: 600;
  color: var(--text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.04em;
  flex-shrink: 0;
}
.deliverable-group__subtotal {
  margin-top: 10px;
  padding-top: 10px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  border-top: 1px solid var(--border-primary);
}
.deliverable-global-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 8px;
}

/* --- Layout: Main + Sidebar --- */
.quote-project-layout {
  display: flex;
  align-items: flex-start;
  gap: var(--space-xl);
  width: 100%;
}
.quote-project-main {
  flex: 1;
  min-width: 0;
}

/* --- Sidebar --- */
.quote-output-sidebar {
  position: sticky;
  top: var(--space-lg);
  width: 300px;
  flex-shrink: 0;
  max-height: calc(100vh - 100px);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  z-index: 2;
  transition: var(--transition-normal);
}
.quote-output-sidebar.collapsed {
  width: 44px;
  min-width: 44px;
}
.quote-output-sidebar.collapsed .sidebar-edge-toggle {
  border-radius: var(--radius-lg);
  width: 100%;
  min-height: 120px;
}
.sidebar-edge-toggle {
  flex-shrink: 0;
  width: 100%;
  padding: var(--space-sm) var(--space-xs);
  border: none;
  border-bottom: 1px solid var(--border-primary);
  background: var(--bg-hover);
  cursor: pointer;
  font-size: var(--font-size-base);
  color: var(--text-secondary);
  transition: var(--transition-fast);
}
.sidebar-edge-toggle:hover {
  background: var(--border-primary);
  color: var(--text-primary);
}
.quote-output-sidebar-body {
  overflow-y: auto;
  padding: var(--space-md) 14px var(--space-lg);
  flex: 1;
  min-height: 0;
}
.output-sidebar-title {
  margin: 0 0 6px;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
}
.output-sidebar-hint {
  margin: 0 0 14px;
  font-size: var(--font-size-xs);
  line-height: var(--line-height-tight);
  color: var(--text-secondary);
}
.output-sidebar-section {
  margin-bottom: var(--space-lg);
  padding-bottom: 14px;
  border-bottom: 1px solid var(--border-primary);
}
.output-sidebar-section:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}
.output-sidebar-subtitle {
  margin: 0 0 10px;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  color: var(--text-secondary);
}
.output-sidebar-subtitle.small {
  font-size: var(--font-size-xs);
  margin-top: var(--space-sm);
}

/* --- Collapsible Sections --- */
.output-sidebar-subtitle.collapsible {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  user-select: none;
  padding: 6px 0;
  margin-bottom: 0;
  border-bottom: 1px solid var(--border-primary, #e5e7eb);
  transition: color 0.15s;
}
.output-sidebar-subtitle.collapsible:hover {
  color: var(--text-primary);
}
.collapse-arrow {
  display: inline-block;
  font-size: 12px;
  transition: transform 0.2s ease;
  flex-shrink: 0;
}
.collapse-arrow.rotated {
  transform: rotate(90deg);
}
.output-sidebar-section.is-collapsed {
  opacity: 0.7;
}
.output-sidebar-section.is-collapsed .collapsible {
  border-bottom-color: transparent;
}
.collapsible-body {
  padding-top: 10px;
}

/* --- Sidebar File Rows --- */
.output-file-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
  padding: var(--space-sm) 10px;
  margin-bottom: var(--space-sm);
  background: var(--bg-hover);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-primary);
  transition: var(--transition-fast);
}
.output-file-row:hover {
  border-color: var(--border-input-hover);
}
.output-file-row--full {
  justify-content: flex-start;
  gap: var(--space-md);
}
.output-file-row .output-file-label {
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
  color: var(--text-tertiary);
  flex: 1;
  min-width: 120px;
  line-height: var(--line-height-tight);
  transition: var(--transition-fast);
}
.output-file-row.is-ready .output-file-label {
  color: var(--success);
}
.output-file-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  justify-content: flex-end;
}
.output-file-type-select {
  height: 26px;
  padding: 4px var(--space-sm);
  font-size: var(--font-size-xs);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  white-space: nowrap;
  transition: var(--transition-fast);
}
.output-file-type-select:hover {
  border-color: var(--border-input-hover);
}

/* --- Sidebar Provision --- */
.sidebar-provision-hint {
  margin-bottom: var(--space-sm);
}
.sidebar-provision-meta p {
  margin: 4px 0;
  font-size: var(--font-size-xs);
}

/* --- Card --- */
.card {
  background: var(--bg-card);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-lg);
  padding: clamp(18px, 2vw, var(--space-xl));
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-sm);
  transition: var(--transition-normal);
}
.card:hover {
  box-shadow: var(--shadow-md);
}
.card h2 {
  margin: 0 0 14px;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
}
.card h3 {
  margin: 18px 0 10px;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}

/* --- Grid Layout --- */
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(min(100%, 260px), 1fr));
  gap: 14px 18px;
  margin-bottom: 14px;
}
.grid label.full {
  grid-column: 1 / -1;
}

/* --- Labels --- */
label {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: var(--font-size-md);
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
}
label.block {
  display: block;
  margin-top: 10px;
}
.block-label {
  display: block;
  margin-top: var(--space-xs);
  margin-bottom: 6px;
  font-weight: var(--font-weight-semibold);
}
.block-full {
  grid-column: 1 / -1;
}

/* --- Inputs --- */
.inp {
  padding: var(--space-sm) var(--space-md);
  border: 1px solid var(--border-input);
  border-radius: var(--radius-md);
  font-size: var(--font-size-lg);
  line-height: var(--line-height-normal);
  color: var(--text-primary);
  background: var(--bg-input);
  transition: var(--transition-fast);
}
.inp:hover {
  border-color: var(--border-input-hover);
}
.inp:focus,
.textarea:focus {
  outline: none;
  border-color: var(--brand-blue);
  box-shadow: 0 0 0 2px rgba(20, 86, 240, 0.1);
}
.inp.narrow {
  max-width: 160px;
}
.inp.qty {
  max-width: 88px;
}
.inp.wide {
  width: 100%;
}
.inp.num {
  max-width: 120px;
}
.inp--customer {
  display: block;
  width: 100%;
  max-width: 520px;
  margin-bottom: var(--space-md);
}
.block-inp {
  width: 100%;
  max-width: 720px;
  box-sizing: border-box;
  margin-top: 6px;
}

/* --- Textarea --- */
.textarea {
  width: 100%;
  box-sizing: border-box;
  padding: var(--space-md);
  border: 1px solid var(--border-input);
  border-radius: var(--radius-md);
  font-size: var(--font-size-lg);
  line-height: var(--line-height-normal);
  min-height: 6.5em;
  color: var(--text-primary);
  background: var(--bg-input);
  transition: var(--transition-fast);
}
.textarea:hover {
  border-color: var(--border-input-hover);
}
.contract-ta {
  font-family: var(--font-mono);
  font-size: var(--font-size-base);
}

/* --- Hint Text --- */
.hint {
  color: var(--text-tertiary);
  font-size: var(--font-size-sm);
  line-height: var(--line-height-normal);
}
.quote-doc-meta-hint {
  margin-top: -4px;
}

/* --- Quote Subject Mode --- */
.quote-subject-mode {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-md) 18px;
  margin-bottom: 14px;
  font-size: var(--font-size-md);
  color: var(--text-primary);
}
.quote-subject-mode .mode-label {
  font-weight: var(--font-weight-bold);
  width: 100%;
}
.quote-subject-mode .mode-opt {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: var(--font-weight-medium);
  cursor: pointer;
}

/* --- Warning Banner --- */
.warn-banner {
  background: var(--warning-bg);
  border: 1px solid var(--warning);
  color: var(--text-primary);
  padding: 10px var(--space-md);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  margin-bottom: var(--space-md);
  line-height: var(--line-height-normal);
}

/* --- Quote Header Preview --- */
.quote-header-preview {
  background: var(--bg-hover);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-md);
  padding: var(--space-md) 14px;
  margin-bottom: 14px;
  font-size: var(--font-size-base);
  line-height: var(--line-height-normal);
  color: var(--text-secondary);
}
.quote-header-preview .preview-title {
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
  font-size: var(--font-size-sm);
}
.quote-header-preview p {
  margin: 4px 0;
}
.preview-empty {
  color: var(--text-tertiary);
  font-style: italic;
  margin: 0 !important;
}

/* --- Quote Doc Actions --- */
.quote-doc-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 14px;
  margin-bottom: var(--space-lg);
}
.link-config {
  font-size: var(--font-size-base);
  color: var(--text-link);
  font-weight: var(--font-weight-semibold);
  text-decoration: none;
  transition: var(--transition-fast);
}
.link-config:hover {
  text-decoration: underline;
  color: var(--text-link-hover);
}

/* --- Buttons --- */
.btn {
  padding: 10px 18px;
  border-radius: var(--radius-md);
  border: 1px solid transparent;
  cursor: pointer;
  font-size: var(--font-size-lg);
  margin-right: var(--space-sm);
  margin-top: var(--space-sm);
  font-weight: var(--font-weight-medium);
  transition: var(--transition-fast);
  outline: none;
}
.btn:focus-visible {
  box-shadow: 0 0 0 2px rgba(20, 86, 240, 0.25);
}
.btn.primary {
  background: var(--brand-blue);
  color: #fff;
  border-color: var(--brand-blue);
  box-shadow: var(--shadow-btn);
}
.btn.primary:hover {
  background: var(--brand-blue-hover);
  border-color: var(--brand-blue-hover);
}
.btn.primary:active {
  background: var(--brand-blue-active);
  border-color: var(--brand-blue-active);
}
.btn.primary:disabled {
  opacity: 0.45;
  cursor: not-allowed;
  pointer-events: none;
}
.btn.secondary {
  background: var(--bg-card);
  color: var(--text-primary);
  border: 1px solid var(--border-primary);
  font-weight: var(--font-weight-medium);
}
.btn.secondary:hover {
  background: var(--bg-hover);
  border-color: var(--border-input-hover);
}
.btn.secondary:active {
  background: var(--border-primary);
}
.btn-sm-pad {
  padding: var(--space-sm) 14px;
  font-size: var(--font-size-base);
  margin-top: 0;
}
.btn-sm {
  padding: 6px var(--space-md);
  font-size: var(--font-size-base);
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-primary);
  background: var(--bg-card);
  color: var(--text-primary);
  cursor: pointer;
  font-weight: var(--font-weight-medium);
  transition: var(--transition-fast);
}
.btn-sm:hover {
  background: var(--bg-hover);
  border-color: var(--border-input-hover);
}
.btn-sm.danger {
  color: var(--danger);
  border-color: var(--danger);
  background: var(--bg-card);
}
.btn-sm.danger:hover {
  background: var(--danger-bg);
  border-color: var(--danger);
}

/* --- Tiny Buttons (Sidebar) --- */
.btn-tiny {
  padding: 4px 10px;
  font-size: var(--font-size-xs);
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-primary);
  cursor: pointer;
  background: var(--bg-card);
  color: var(--text-secondary);
  white-space: nowrap;
  transition: var(--transition-fast);
}
.btn-tiny:hover:not(:disabled) {
  background: var(--bg-hover);
}
.btn-tiny:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.btn-tiny.primary {
  background: var(--brand-blue);
  border-color: var(--brand-blue);
  color: #fff;
}
.btn-tiny.primary:hover:not(:disabled) {
  background: var(--brand-blue-hover);
  border-color: var(--brand-blue-hover);
}
.btn-tiny.secondary {
  background: var(--bg-card);
}
.btn-block-sidebar {
  width: 100%;
  margin-top: var(--space-sm);
}

/* --- Module Entry Mode --- */
.module-entry-mode-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-md) 18px;
  margin-bottom: 14px;
  padding: 10px var(--space-md);
  background: var(--bg-hover);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-primary);
}
.module-mode-label {
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-right: 4px;
}
.mode-opt-inline {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-md);
  color: var(--text-secondary);
  cursor: pointer;
}

/* --- AI Panel --- */
.quote-ai-panel {
  margin-bottom: 18px;
  padding: 14px var(--space-lg);
  background: var(--info-bg);
  border: 1px solid var(--brand-blue);
  border-radius: var(--radius-md);
}
.quote-ai-panel .hint {
  margin-top: 0;
}
.ai-char-count {
  font-size: 12px;
  color: var(--text-secondary);
  text-align: right;
  margin-top: 4px;
}
.ai-char-count.warn { color: #d97706; }
.ai-char-count.over { color: #dc2626; }
.ai-file-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-md);
  margin: 10px 0;
}
.ai-file-btn {
  position: relative;
  cursor: pointer;
  display: inline-block;
  margin-top: 0;
}
.ai-file-btn.disabled {
  opacity: 0.65;
  cursor: not-allowed;
  pointer-events: none;
}
.quote-calc-card {
  position: relative;
}
.quote-calc-actions {
  margin-top: 12px;
}
.quote-calc-loading-panel {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 8px;
  background: var(--surface-muted, #f5f7fa);
  border: 1px solid var(--border, #e5e7eb);
}
.quote-calc-spinner,
.quote-calc-inline-spinner {
  width: 22px;
  height: 22px;
  border: 2.5px solid var(--border, #e5e7eb);
  border-top-color: var(--primary, #2563eb);
  border-radius: 50%;
  animation: quote-calc-spin 0.75s linear infinite;
  flex-shrink: 0;
}
.quote-calc-inline-spinner {
  width: 14px;
  height: 14px;
  border-width: 2px;
  display: inline-block;
  vertical-align: middle;
  margin-right: 6px;
}
@keyframes quote-calc-spin {
  to { transform: rotate(360deg); }
}
.duration-coeff-row,
.duration-edit-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin: 10px 0;
}
.duration-edit-row {
  padding: 10px 12px;
  border-radius: 8px;
  background: var(--surface-muted, #f8fafc);
}
.btn.primary .quote-calc-inline-spinner {
  border-top-color: #fff;
  border-color: rgba(255, 255, 255, 0.35);
}
.visually-hidden-file {
  position: absolute;
  width: 0.01px;
  height: 0.01px;
  opacity: 0;
  overflow: hidden;
  z-index: -1;
}
.ai-file-name {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
}
.ai-merge-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px var(--space-lg);
  margin: var(--space-md) 0;
  font-size: var(--font-size-md);
  color: var(--text-primary);
}
.ai-merge-label {
  font-weight: var(--font-weight-semibold);
}

/* --- Module Block --- */
.module-block {
  border: 1px solid var(--border-primary);
  background: var(--bg-hover);
  padding: var(--space-lg);
  margin-bottom: 14px;
  border-radius: var(--radius-md);
  transition: var(--transition-fast);
}
.module-block:hover {
  border-color: var(--border-input-hover);
}
.mod-head {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  margin-bottom: 10px;
}
.mod-head--deliverable .deliverable-field {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary);
}
.mod-name {
  flex: 1;
  min-width: 200px;
}
.price-adjust-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: flex-end;
  margin: 10px 0;
}
.chk-inline {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* --- Item Table (Module Items) --- */
.item-table-head,
.item-row {
  display: grid;
  grid-template-columns: minmax(120px, 1fr) minmax(120px, 160px) 72px 52px 100px 44px;
  gap: 10px;
  align-items: center;
  margin-bottom: var(--space-sm);
}
.item-table-head {
  margin-top: 6px;
  padding: 10px 4px var(--space-md);
  border-bottom: 2px solid var(--text-secondary);
  background: linear-gradient(to bottom, var(--bg-hover), var(--bg-card));
  border-radius: var(--radius-sm) var(--radius-sm) 0 0;
}
.th {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  line-height: var(--line-height-tight);
}
.th-label-text {
  flex: 0 1 auto;
}
.th-with-hint {
  position: relative;
  display: flex;
  flex-direction: row;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}
.th-hint-icon {
  flex-shrink: 0;
  width: 22px;
  height: 22px;
  margin: 0;
  padding: 0;
  border: 1px solid var(--text-tertiary);
  border-radius: 50%;
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-bold);
  line-height: 1;
  cursor: pointer;
  box-sizing: border-box;
  transition: var(--transition-fast);
}
.th-hint-icon:hover,
.th-hint-icon:focus {
  outline: none;
  border-color: var(--brand-blue);
  color: var(--brand-blue);
  box-shadow: 0 0 0 2px rgba(20, 86, 240, 0.15);
}
.th-hint-popover {
  position: absolute;
  top: 100%;
  left: 0;
  z-index: 40;
  margin-top: 6px;
  max-width: min(288px, calc(100vw - 48px));
  padding: 10px var(--space-md);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--text-secondary);
  line-height: var(--line-height-normal);
  background: var(--bg-card);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
}
.item-col-qty .th-hint-popover {
  left: auto;
  right: 0;
}
.item-row {
  padding: 2px 0;
}
.item-col-actions {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 2px;
}
.item-row .inp.narrow {
  max-width: none;
  width: 100%;
}
.item-row .inp {
  min-width: 0;
}

/* --- Risk Grid & Checkboxes --- */
.risk-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 18px;
  margin: 14px 0;
  font-size: var(--font-size-md);
  color: var(--text-primary);
}
.chk {
  flex-direction: row;
  align-items: center;
  font-weight: var(--font-weight-medium);
}

/* --- Result Box --- */
.result-box {
  margin-top: 18px;
  padding: var(--space-lg);
  background: var(--success-bg);
  border: 1px solid var(--success);
  border-radius: var(--radius-md);
  font-size: var(--font-size-lg);
  line-height: var(--line-height-relaxed);
  color: var(--text-primary);
}
.result-box h3 {
  color: var(--text-primary);
}
.result-box strong {
  color: var(--text-primary);
}

/* --- Button Rows --- */
.btn-row {
  margin-top: 10px;
}
.export-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.export-row .btn {
  margin-top: 0;
}

/* --- Status Messages --- */
.ok {
  color: var(--success);
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
}
.err {
  color: var(--danger);
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
}

/* --- Placeholder --- */
.placeholder {
  padding: var(--space-xxl);
  color: var(--text-secondary);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-medium);
}

/* --- Preset Select --- */
.preset-select {
  min-width: 200px;
  max-width: min(100%, 400px);
  flex: 1;
  font-size: var(--font-size-md);
}

/* --- Contract Supplement Card --- */
.contract-supplement-card .subh {
  margin: 18px 0 10px;
  font-size: var(--font-size-base);
  color: var(--text-primary);
}
.contract-grid-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-md);
  margin-top: 10px;
  align-items: end;
}
.compact-contract .inp.wide {
  min-width: 160px;
}

/* --- SLA Block --- */
.sla-block {
  margin-top: var(--space-xs);
}
.sla-label-row {
  position: relative;
  display: inline-flex;
  align-items: flex-start;
  gap: var(--space-sm);
  margin-bottom: 6px;
  flex-wrap: wrap;
}
.sla-label-text {
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  font-size: var(--font-size-md);
}
.sla-hint-popover {
  max-width: min(360px, calc(100vw - 48px));
}
.sla-check-grid {
  margin-top: var(--space-xs);
  margin-bottom: var(--space-sm);
}
.sla-extra-label {
  margin-top: var(--space-sm);
}

/* --- Autosave --- */
.autosave-msg {
  margin-left: 10px;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
}
.autosave-hint {
  margin-top: var(--space-sm);
}

/* --- Acceptance Test Cases --- */
.acceptance-tc-subh {
  margin-top: 20px;
  margin-bottom: 6px;
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}
.acceptance-tc-toolbar {
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 14px;
  margin-bottom: var(--space-sm);
}
.acceptance-tc-wrap {
  overflow-x: auto;
  margin: var(--space-sm) 0 var(--space-md);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
}
.acceptance-tc-table {
  width: max-content;
  min-width: 100%;
  border-collapse: collapse;
  font-size: var(--font-size-sm);
  table-layout: fixed;
}
.acceptance-tc-table thead th.atc-th {
  background: var(--bg-hover);
  border: 1px solid var(--border-primary);
  padding: var(--space-sm) 6px;
  font-weight: var(--font-weight-semibold);
  color: var(--text-secondary);
  white-space: nowrap;
  position: sticky;
  top: 0;
  z-index: 1;
  width: 15ch;
  min-width: 15ch;
  max-width: 15ch;
  box-sizing: border-box;
  overflow: hidden;
  text-overflow: ellipsis;
}
.acceptance-tc-table thead th.atc-th-narrow {
  width: 6.5rem;
  min-width: 6.5rem;
  max-width: 6.5rem;
}
.acceptance-tc-table thead th.atc-th-action {
  width: 40px;
  min-width: 40px;
  max-width: 40px;
}
.acceptance-tc-tr {
  height: 44px;
}
.acceptance-tc-table tbody tr:nth-child(even) td.atc-td {
  background: var(--bg-hover);
}
.acceptance-tc-table tbody td.atc-td {
  vertical-align: middle;
  padding: 4px 6px;
  border: 1px solid var(--border-primary);
  background: var(--bg-card);
  width: 15ch;
  max-width: 15ch;
  min-width: 15ch;
  overflow: hidden;
}
.acceptance-tc-table tbody td.atc-td-narrow {
  width: 6.5rem;
  max-width: 6.5rem;
  min-width: 6.5rem;
}
.acceptance-tc-table tbody td.atc-td-action {
  width: 40px;
  max-width: 40px;
  min-width: 40px;
  text-align: center;
}
.atc-cell-input,
.acceptance-tc-table .atc-select {
  display: block;
  width: 100%;
  height: 34px;
  box-sizing: border-box;
  margin: 0;
  padding: 4px var(--space-sm);
  font-size: var(--font-size-sm);
  line-height: var(--line-height-tight);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-xs);
  background: var(--bg-card);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: var(--transition-fast);
}
.acceptance-tc-table .atc-select {
  cursor: pointer;
  max-width: 100%;
}
.atc-cell-input:focus,
.acceptance-tc-table .atc-select:focus {
  outline: none;
  border-color: var(--brand-blue);
  box-shadow: 0 0 0 2px rgba(20, 86, 240, 0.1);
}

/* --- Quote Validity --- */
.quote-validity-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-top: 6px;
}
.quote-validity-days {
  width: 7rem;
  min-width: 6rem;
}
.quote-validity-kind {
  min-width: 8rem;
}
.quote-validity-hint {
  margin-top: var(--space-sm);
  margin-bottom: 0;
}
.quote-validity-legacy {
  margin-top: 10px;
  font-size: var(--font-size-sm);
  word-break: break-word;
}

/* --- Drawer / Modal --- */
.drawer-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: var(--z-modal);
  padding: var(--space-lg);
  box-sizing: border-box;
}
.drawer {
  width: min(760px, 96vw);
  max-height: 90vh;
  overflow: auto;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-lg);
}
.drawer-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: var(--space-md) 14px;
  border-bottom: 1px solid var(--border-primary);
}
.drawer-header h3 {
  margin: 0;
  font-size: var(--font-size-lg);
  color: var(--text-primary);
}
.drawer-body {
  padding: 14px;
}
.close-btn {
  border: none;
  background: transparent;
  font-size: 22px;
  line-height: 1;
  cursor: pointer;
  color: var(--text-secondary);
  transition: var(--transition-fast);
}
.close-btn:hover {
  color: var(--text-primary);
}

/* --- Provision --- */
.actions {
  margin-bottom: 18px;
}
.provision-meta p {
  margin: 6px 0;
}
.provision-steps ul {
  margin: var(--space-sm) 0 0;
  padding-left: 18px;
}
.provision-steps li {
  margin: 4px 0;
}

/* --- Save Bar (Fixed Bottom) --- */
.quote-save-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 40;
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border-top: 1px solid var(--border-primary);
  box-shadow: 0 -6px 24px rgba(0, 0, 0, 0.06);
  padding: var(--space-md) clamp(var(--space-lg), 3vw, 36px);
  box-sizing: border-box;
}
.quote-save-bar-inner {
  max-width: none;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-lg);
}
.quote-save-bar-left {
  flex: 1;
  min-width: 0;
  font-size: var(--font-size-base);
}
.quote-save-all-btn {
  flex-shrink: 0;
  margin: 0;
  padding: 10px 22px;
}

/* --- Data Table (Payment / Milestones) --- */
.table-wrap {
  overflow-x: auto;
  margin: var(--space-sm) 0 var(--space-md);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-md);
}
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: var(--font-size-base);
}
.data-table thead th {
  background: var(--bg-hover);
  border: 1px solid var(--border-primary);
  padding: var(--space-sm) var(--space-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-secondary);
  white-space: nowrap;
  text-align: left;
  position: sticky;
  top: 0;
  z-index: 1;
}
.data-table tbody td {
  padding: var(--space-sm) var(--space-md);
  border: 1px solid var(--border-primary);
  vertical-align: middle;
}
.data-table tbody tr:nth-child(even) {
  background: var(--bg-hover);
}
.data-table tbody tr:hover {
  background: var(--bg-page);
}

/* --- Link Table Modal --- */
.link-table-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  max-height: 50vh;
  overflow-y: auto;
}
.link-table-row {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-sm) var(--space-md);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: var(--transition-fast);
}
.link-table-row:hover {
  background: var(--bg-hover);
  border-color: var(--border-input-hover);
}
.link-table-title {
  flex: 1;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
}
.link-table-mod {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
  background: var(--bg-hover);
  padding: 2px var(--space-sm);
  border-radius: var(--radius-xs);
}

/* --- Responsive --- */

/* 全局防溢出保护 */
.quote-project-page {
  overflow-x: hidden;
}

/* ===== 平板 & 小桌面 (≤1100px) ===== */
@media (max-width: 1100px) {
  .quote-project-layout {
    flex-direction: column;
  }
  .quote-output-sidebar {
    position: relative;
    top: 0;
    width: 100%;
    max-width: none;
    max-height: none;
  }
  .quote-output-sidebar.collapsed {
    width: 100%;
    min-height: 0;
  }
  .quote-output-sidebar.collapsed .sidebar-edge-toggle {
    min-height: auto;
    padding: 10px;
  }
  .quote-save-bar {
    position: relative;
    bottom: auto;
    border-radius: var(--radius-md);
    margin: var(--space-md) 0;
  }
}

/* ===== 大手机 / 小平板 (≤768px) ===== */
@media (max-width: 768px) {
  .quote-project-page {
    padding: var(--space-sm);
  }
  .quote-project-layout {
    gap: var(--space-md);
  }

  /* 模块头部：换行堆叠 */
  .mod-head {
    gap: 6px;
  }
  .mod-name {
    min-width: 120px;
    flex: 1 1 100%;
  }
  .preset-select {
    min-width: 140px;
    flex: 1 1 auto;
  }

  /* 功能清单表格：隐藏不调价和金额列 */
  .item-col-excl,
  .item-col-lineamt {
    display: none !important;
  }
  .item-table-head,
  .item-row {
    grid-template-columns: 1fr 100px 60px 36px;
    gap: 4px;
  }

  /* 商务调价行堆叠 */
  .price-adjust-row {
    flex-direction: column;
    align-items: stretch;
  }
  .price-adjust-row label {
    width: 100%;
  }
  .price-adjust-row .inp {
    width: 100%;
    box-sizing: border-box;
  }

  /* 双列网格改单列 */
  .contract-grid-2 {
    grid-template-columns: 1fr;
  }

  /* 保存栏 */
  .quote-save-bar-inner {
    flex-direction: column;
    align-items: stretch;
    gap: var(--space-sm);
  }
  .quote-save-all-btn {
    width: 100%;
    text-align: center;
  }

  /* 交付物分组头部 */
  .deliverable-group__header {
    flex-wrap: wrap;
  }

  /* 侧边栏操作按钮 */
  .output-file-row {
    flex-direction: column;
    align-items: stretch;
    gap: 6px;
  }
  .output-file-actions {
    justify-content: stretch;
  }
  .output-file-actions .btn-tiny {
    flex: 1;
    text-align: center;
  }
  .output-file-type-select {
    width: 100%;
  }
}

/* ===== 手机竖屏 (≤480px) ===== */
@media (max-width: 480px) {
  .quote-project-page {
    padding: 8px;
  }

  /* 功能清单表格进一步精简 */
  .item-table-head,
  .item-row {
    grid-template-columns: 1fr 80px 50px 32px;
    gap: 3px;
    font-size: 13px;
  }
  .item-row .inp {
    font-size: 13px;
    padding: 6px 4px;
  }

  /* 模块头部更紧凑 */
  .mod-head {
    gap: 4px;
  }
  .mod-name {
    min-width: 100px;
    font-size: 14px;
  }
  .preset-select {
    min-width: 100px;
    font-size: 13px;
  }
  .mod-head .btn-sm {
    font-size: 11px;
    padding: 4px 8px;
  }

  /* 通用输入框适配 */
  .inp {
    font-size: 14px;
  }
  .btn {
    font-size: 13px;
    padding: 8px 12px;
  }

  /* 侧边栏输出区域 */
  .output-sidebar-section {
    padding: 10px 8px;
  }
  .output-sidebar-subtitle {
    font-size: 13px;
  }

  /* 报价计算区域 */
  .calc-prefs-grid {
    grid-template-columns: 1fr !important;
  }

  /* 验收条款表格 */
  .acceptance-tc-table {
    font-size: 11px;
  }
  .acceptance-tc-table th,
  .acceptance-tc-table td {
    padding: 4px 2px;
  }

  /* 数据表格 */
  .data-table {
    font-size: 12px;
  }
  .data-table th,
  .data-table td {
    padding: 6px 4px;
  }

  /* 合同补充信息 */
  .compact-contract .inp.wide {
    min-width: 100px;
  }
}
/* Agent 智能引导面板 */
.quote-agent-panel { padding: 16px 0; }
.agent-session-card { border: 1px solid #e5e6eb; border-radius: 8px; padding: 16px; margin-bottom: 12px; }
.agent-session-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.agent-status { display: inline-block; padding: 2px 10px; border-radius: 100px; font-size: 12px; font-weight: 500; }
.agent-status--active { background: #e8ffea; color: #00b42a; }
.agent-status--ended { background: #f2f3f5; color: #8f959e; }
.agent-meta { font-size: 12px; color: #8f959e; }
.agent-share-row { display: flex; gap: 8px; margin-bottom: 12px; }
.agent-actions { display: flex; gap: 8px; flex-wrap: wrap; }
.agent-empty { text-align: center; padding: 32px; color: #8f959e; }
.agent-empty p { margin-bottom: 12px; }
.agent-ended-list { margin-top: 8px; }
.agent-ended-item { display: flex; align-items: center; gap: 8px; padding: 8px 12px; border: 1px solid #e5e6eb; border-radius: 6px; margin-bottom: 6px; font-size: 13px; }
.agent-ended-item span:first-child { flex: 1; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 1000; display: flex; align-items: center; justify-content: center; }
.modal-card { background: #fff; border-radius: 12px; padding: 24px; width: 90%; max-width: 500px; box-shadow: 0 8px 32px rgba(0,0,0,0.12); }
.modal-card--agent-create { max-width: 600px; }
.modal-card h3 { margin: 0 0 16px; font-size: 16px; }
.modal-actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 16px; }
.btn.danger { background: #f54a45; color: #fff; }
.btn.danger:hover { background: #d63530; }
.btn.small { padding: 4px 10px; font-size: 12px; }
.agent-bg-hint { line-height: 1.5; }
.agent-bg-upload-row { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
.agent-bg-upload-note { font-size: 12px; }
.agent-bg-att-list { list-style: none; margin: 10px 0 0; padding: 0; max-height: 220px; overflow-y: auto; border: 1px solid #e5e6eb; border-radius: 8px; }
.agent-bg-att-item { border-bottom: 1px solid #f2f3f5; }
.agent-bg-att-item:last-child { border-bottom: none; }
.agent-bg-att-label { display: flex; align-items: center; gap: 8px; padding: 8px 10px; cursor: pointer; font-size: 13px; }
.agent-bg-att-label:hover { background: #f7f8fa; }
.agent-bg-att-name { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.agent-bg-att-meta { flex-shrink: 0; font-size: 12px; color: #8f959e; }
.quote-modal-root {
  position: fixed;
  inset: 0;
  z-index: 1200;
  background: rgba(15, 23, 42, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  box-sizing: border-box;
}
.quote-modal-card {
  background: #fff;
  border-radius: 14px;
  padding: 22px 24px 20px;
  max-width: 520px;
  width: 100%;
  max-height: 86vh;
  overflow: auto;
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.18);
}
.quote-modal-card--wide { max-width: 640px; }
.quote-modal-card h3 { margin: 0 0 12px; font-size: 17px; color: #0f172a; }
.quote-validation-list,
.quote-regen-task-list {
  margin: 12px 0 0;
  padding-left: 1.2rem;
  color: #334155;
  line-height: 1.55;
  font-size: 14px;
}
.quote-regen-task-list { list-style: none; padding-left: 0; }
.quote-regen-task-list li {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  margin-bottom: 8px;
  background: #f8fafc;
}
.quote-regen-task-list li.is-done { border-color: #bbf7d0; background: #ecfdf5; }
.quote-regen-task-label { flex: 1; min-width: 140px; }
.ok-tag { font-size: 12px; color: #047857; font-weight: 600; }
.quote-modal-actions { display: flex; justify-content: flex-end; margin-top: 16px; }
.quote-error-pre {
  white-space: pre-wrap;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 13px;
  background: #f1f5f9;
  border-radius: 8px;
  padding: 12px;
  margin: 10px 0 0;
  max-height: 40vh;
  overflow: auto;
}
.quote-output-sidebar.price-stale {
  box-shadow: inset 0 0 0 2px rgba(245, 158, 11, 0.65);
  border-radius: 12px;
}
.autosave-msg.warn { color: #b45309; }
</style>
