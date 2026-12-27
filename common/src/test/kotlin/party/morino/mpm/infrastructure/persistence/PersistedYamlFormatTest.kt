/*
 * Written in 2026 by Nikomaru <nikomaru@nikomaru.dev>
 *
 * To the extent possible under law, the author(s) have dedicated all copyright and related and neighboring rights to this software to the public domain worldwide.This software is distributed without any warranty.
 *
 * You should have received a copy of the CC0 Public Domain Dedication along with this software.
 * If not, see <http://creativecommons.org/publicdomain/zero/1.0/>.
 */

package party.morino.mpm.infrastructure.persistence

import com.charleskorn.kaml.Yaml
import kotlinx.serialization.KSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import party.morino.mpm.api.domain.plugin.dto.ManagedPluginDto
import party.morino.mpm.api.domain.project.lock.MpmLock

/**
 * 既存サーバーにある YAML を、kaml の更新後も同じ形で読み書きできることを検証する
 *
 * 期待値は kaml 0.77.1 が書き出した内容。読み込んで書き戻した結果が1文字でも変われば失敗する。
 */
@DisplayName("Persisted YAML - format compatibility")
class PersistedYamlFormatTest {
    private val lockYaml =
        """
        lockfileVersion: "1.0"
        generatedAt: "2025-01-15T10:30:00Z"
        plugins:
          "LuckPerms":
            version:
              raw: "v5.4.102"
              normalized: "5.4.102"
            download:
              downloadId: "123"
              fileName: "LuckPerms-Bukkit-5.4.102.jar"
              url: "https://example.com/LuckPerms.jar?a=1&b=2#frag"
              sha256: null
            repository:
              type: "GITHUB"
              id: "LuckPerms/LuckPerms"
            installedAt: "2025-01-15T10:30:00Z"
        """.trimIndent()

    // 説明文には引用符・改行・日本語・折り返しが起きる長い行を含め、エスケープと折り返し位置の差も検出する
    private val metadataYaml =
        """
        schemaVersion: 2
        pluginInfo:
          name: "CarbonChat"
          version: "1.10"
          description: "日本語: \"quoted\" # not a comment\nsecond line that is long enough to\
            \ go past the eighty column mark where emitters fold"
          main: null
          author: "null"
          website: ""
        mpmInfo:
          repository:
            type: "MODRINTH"
            id: "QzooIsZI"
          version:
            current:
              raw: "1.10"
              normalized: "1.10"
            latest:
              raw: "1.10"
              normalized: "1.10"
            lastChecked: "2026-01-24T14:14:57.983102138Z"
          download:
            downloadId: "6gfp1kIe"
            fileName: "CarbonChat-1.10.jar"
            url: null
            sha256: null
          settings:
            lock: true
            autoUpdate: false
            autoCheck: null
          history:
          - version: "1.10"
            installedAt: "2026-01-24T14:14:57.758020825Z"
            action: "add"
          versionPattern: "^v?(\\d+)$"
          fileNamePattern: null
          fileNameTemplate: null
        """.trimIndent()

    /** 読み込んで書き戻した結果が元のテキストと一致することを確認する */
    private fun <T> assertUnchanged(
        serializer: KSerializer<T>,
        yaml: String
    ) {
        val decoded = Yaml.default.decodeFromString(serializer, yaml)
        assertEquals(yaml, Yaml.default.encodeToString(serializer, decoded))
    }

    @Test
    @DisplayName("rewrites an existing lock file unchanged")
    fun lockFileIsUnchanged() = assertUnchanged(MpmLock.serializer(), lockYaml)

    @Test
    @DisplayName("rewrites an existing metadata file unchanged")
    fun metadataFileIsUnchanged() = assertUnchanged(ManagedPluginDto.serializer(), metadataYaml)
}