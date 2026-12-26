<template>
  <Stack gap="normal">
    <div class="step-panel" :class="{ 'step-panel--invalid': invalid }">
      <HtmlMonacoEditor
        v-if="selectedFramework === 'HTML'"
        ref="control"
        :model-value="htmlSource"
        @update:model-value="updateHtmlSource"
      />

      <Upload
        v-else
        ref="control"
        height="160px"
        :model-value="files"
        directory
        hint="请上传包含 index.html 的静态构建产物文件夹"
        @update:model-value="updateFiles"
      />
    </div>
    <p v-if="invalid && validation">
      <FormControlValidation variant="error">
        {{ validation }}
      </FormControlValidation>
    </p>
  </Stack>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { HtmlMonacoEditor } from '@/components/monaco-editor'
import { Stack } from '@/components/primer-vue/Stack'
import { Upload } from '@/components/primer-vue/Upload'
import type { UploadFile } from '@/components/primer-vue/Upload'
import { FormControlValidation } from '@/components/primer-vue/FormControl'

interface Props {
  selectedFramework: string
  files: UploadFile[]
  htmlSource: string
  invalid?: boolean
  validation?: string
}

withDefaults(defineProps<Props>(), {
  invalid: false,
  validation: '',
})

const emit = defineEmits<{
  'update:files': [value: UploadFile[]]
  'update:html-source': [value: string]
}>()

const control = ref<{ focus(): void } | null>(null)
defineExpose({ focus: () => control.value?.focus() })

function updateFiles(value: UploadFile[]) {
  emit('update:files', value)
}

function updateHtmlSource(value: string) {
  emit('update:html-source', value)
}
</script>

<style scoped>
.step-panel--invalid :deep(.html-editor-wrapper),
.step-panel--invalid :deep([data-component='Upload.Drop']) {
  border-color: var(--borderColor-danger-emphasis, #cf222e);
}

.step-panel--invalid :deep(.html-editor-wrapper:focus-within) {
  outline-color: var(--borderColor-danger-emphasis, #cf222e);
}

.icon-svg {
  margin-top: 2px;
  margin-right: 4px;
  flex-shrink: 0;
}
</style>
