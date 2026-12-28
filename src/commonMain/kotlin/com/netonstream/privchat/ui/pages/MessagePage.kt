package com.netonstream.privchat.ui.pages

import com.netonstream.privchat.ui.icons.PrivChatIcons
import com.netonstream.privchat.ui.emoji.AppleEmojiInput
import com.netonstream.privchat.ui.emoji.AppleEmojiPicker
import com.netonstream.privchat.ui.sticker.StickerUiBridge
import com.netonstream.privchat.ui.emoji.rememberAppleEmojiEditorController
import com.netonstream.privchat.ui.emoji.appleEmoji
import com.tencent.kuikly.compose.ui.semantics.testTag
import com.netonstream.privchat.ui.group.GroupPinPolicy
import com.netonstream.privchat.ui.group.GroupPinsState
import com.netonstream.privchat.ui.group.PinTestTags
import com.netonstream.privchat.ui.group.GroupUiError
import com.gearui.components.icon.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import com.netonstream.privchat.ui.components.MessageSendStatus
import com.gearui.foundation.interaction.PressableFeedback
import com.gearui.components.link.LinkSize
import com.gearui.components.link.LinkButton
import com.tencent.kuikly.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.*
import com.netonstream.privchat.sdk.ConnectionState
import com.netonstream.privchat.sdk.SdkError
import com.netonstream.privchat.sdk.dto.ChannelListEntry
import com.netonstream.privchat.ui.error.UserFacingError
import com.netonstream.privchat.sdk.dto.ContentMessageType
import com.netonstream.privchat.sdk.dto.GroupMemberEntry
import com.netonstream.privchat.sdk.dto.MessageReadStatsView
import com.netonstream.privchat.sdk.dto.MessageEntry
import com.netonstream.privchat.sdk.dto.MessageStatus
import com.netonstream.privchat.sdk.dto.PresenceEntry
import com.netonstream.privchat.sdk.dto.contentType
import com.netonstream.privchat.ui.PrivChat
import com.netonstream.privchat.ui.models.*
import com.netonstream.privchat.ui.components.ChatAvatar
import com.netonstream.privchat.ui.components.DefaultMessageReactions
import com.netonstream.privchat.ui.components.MessageAction
import com.netonstream.privchat.ui.components.MessageActionKind
import com.netonstream.privchat.ui.components.MessageActionPolicy
import com.netonstream.privchat.ui.components.MessageActionsMenu
import com.netonstream.privchat.ui.components.MentionPickerSheet
import com.netonstream.privchat.ui.search.MentionQuery
import com.netonstream.privchat.ui.components.MessageContent
import com.netonstream.privchat.ui.components.ReadReceiptsSheet
import com.netonstream.privchat.ui.media.MediaDownloadManager
import com.netonstream.privchat.ui.media.awaitLocalMediaPath
import com.netonstream.privchat.ui.media.MediaDownloadState
import com.netonstream.privchat.ui.media.MediaSaver
import com.netonstream.privchat.ui.platform.ClipboardBridge
import com.tencent.kuikly.compose.foundation.gestures.detectTapGestures
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.offlineStatus
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.onlineStatus
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.messageBubbleOther
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.systemMessageStyle
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.messageBubbleSelf
import com.netonstream.privchat.ui.common.base.PrivChatThemeExtension.messageTextOther
import com.netonstream.privchat.ui.utils.Formatter
import com.netonstream.privchat.ui.i18n.PrivChatI18n
import com.netonstream.privchat.ui.i18n.PrivChatStrings
import com.netonstream.privchat.ui.i18n.withArgs
import com.netonstream.privchat.ui.i18n.historySummary
import com.gearui.foundation.keyboard.keyboardDismissExempt
import com.gearui.theme.Theme
import com.gearui.foundation.primitives.Text
import com.gearui.components.timeline.Timeline
import com.gearui.components.timeline.TimelineDirection
import com.gearui.components.timeline.TimelinePaging
import com.gearui.components.timeline.TimelineFollow
import com.gearui.components.timeline.TimelinePage
import com.gearui.foundation.primitives.ScrollView
import com.gearui.foundation.typography.IconSizes
import com.gearui.foundation.avatar.AvatarSizeTokens
import com.gearui.primitives.HorizontalSpacer
import com.gearui.primitives.VerticalSpacer
import com.tencent.kuikly.compose.ui.unit.Dp
import com.gearui.primitives.composite.Card
import com.gearui.components.navbar.NavBar
import com.gearui.components.navbar.NavBarItem
import com.gearui.components.contextmenu.ContextMenu
import com.gearui.components.contextmenu.ContextMenuItem
import com.gearui.components.icon.Icons
import com.gearui.components.popover.PopoverPlacement
import com.gearui.gestures.swipeDismiss
import com.gearui.gestures.DismissDirection
import com.gearui.gestures.SwipeDismissConfig
import com.netonstream.privchat.ui.platform.HapticBridge
import com.tencent.kuikly.compose.animation.core.Animatable
import com.tencent.kuikly.compose.animation.core.spring
import com.tencent.kuikly.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import com.gearui.foundation.primitives.Icon
import com.gearui.components.input.Input
import com.gearui.components.input.InputSize
import com.gearui.components.button.Button
import com.gearui.components.button.ButtonShape
import com.gearui.components.button.ButtonTheme
import com.gearui.components.button.ButtonSize
import com.gearui.components.empty.EmptyState
import com.gearui.components.actionsheet.ActionSheet
import com.gearui.components.actionsheet.ActionSheetItem
import com.netonstream.privchat.sdk.dto.BotMenu
import com.netonstream.privchat.sdk.dto.BotMenuAction
import com.netonstream.privchat.sdk.dto.BotMenuItem
import com.netonstream.privchat.sdk.dto.SendMessageOptions
import com.netonstream.privchat.ui.platform.ExternalLinkBridge
import com.netonstream.privchat.ui.utils.BotMenuController
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import com.gearui.components.dialog.ConfirmDialog
import com.gearui.components.dialog.Dialog
import com.gearui.components.toast.Toast
import com.gearui.components.swiper.Swiper
import com.gearui.components.swiper.SwiperNavigation
import com.gearui.components.swiper.SwiperIndicatorPosition
import com.gearui.runtime.LocalRuntimeEnvironment
import com.tencent.kuikly.compose.ui.platform.LocalSoftwareKeyboardController
import com.tencent.kuikly.compose.ui.platform.LocalFocusManager
import com.tencent.kuikly.compose.ui.focus.FocusRequester
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.border
import com.tencent.kuikly.compose.foundation.clickable
import com.tencent.kuikly.compose.foundation.layout.*
import com.tencent.kuikly.compose.foundation.layout.ExperimentalLayoutApi
import com.tencent.kuikly.compose.foundation.layout.FlowRow
import com.tencent.kuikly.compose.foundation.shape.RoundedCornerShape
import com.tencent.kuikly.compose.foundation.lazy.rememberLazyListState
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.draw.clip
import com.tencent.kuikly.compose.ui.draw.alpha
import com.tencent.kuikly.compose.ui.zIndex
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.netonstream.privchat.ui.RecallDrafts
import com.netonstream.privchat.ui.common.base.currentTimeMillis
import com.tencent.kuikly.compose.ui.graphics.Color
import com.tencent.kuikly.compose.ui.text.LinkAnnotation
import com.tencent.kuikly.compose.ui.text.LinkInteractionListener
import com.tencent.kuikly.compose.ui.text.SpanStyle
import com.tencent.kuikly.compose.ui.text.TextLinkStyles
import com.tencent.kuikly.compose.ui.text.buildAnnotatedString
import com.tencent.kuikly.compose.ui.text.withLink
import com.gearui.foundation.primitives.StyledText
import com.tencent.kuikly.compose.ui.input.pointer.pointerInput
import com.tencent.kuikly.compose.ui.input.pointer.changedToUp
import com.tencent.kuikly.compose.ui.platform.LocalDensity
import com.tencent.kuikly.compose.foundation.gestures.awaitEachGesture
import com.tencent.kuikly.compose.foundation.gestures.awaitFirstDown
import com.tencent.kuikly.compose.animation.core.rememberInfiniteTransition
import com.tencent.kuikly.compose.animation.core.animateFloat
import com.tencent.kuikly.compose.animation.core.animateFloatAsState
import com.tencent.kuikly.compose.animation.core.infiniteRepeatable
import com.tencent.kuikly.compose.animation.core.tween
import com.tencent.kuikly.compose.animation.core.RepeatMode
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.ULong
import kotlin.math.PI
import kotlin.math.sin

private enum class InputPanelMode {
    NONE,
    EMOJI,
    STICKER,
    PLUS,
}

private enum class VoiceRecordingState {
    IDLE,
    RECORDING,
    CANCEL_ZONE,
}

/** 录制时长不足此时长（ms）静默丢弃 */
/** 客户端 channel_type：1=私聊，2=群。 */
private const val GROUP_CHANNEL_TYPE = 2

private const val VOICE_MIN_DURATION_MS = 1000L

/** 最长录制时长（ms），超过自动发送 */
private const val VOICE_MAX_DURATION_MS = 60_000L

private fun logMessageInputBar(message: String) {
    println("[MessageInputBar] $message")
}

/**
 * 拉 / 弹 bot 菜单。BOT_INTERACTION_SPEC §3.2-§3.3：菜单获取走 transfer，
 * 命中缓存秒开；失败 toast 不阻塞聊天。
 */
private fun showBotMenu(
    channel: ChannelListEntry,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    BotMenuController.getCached(channel.channelId)?.let { menu ->
        presentBotMenuSheet(channel, menu, scope, onError)
        return
    }
    Toast.show(PrivChatI18n.current.menuLoading)
    scope.launch {
        BotMenuController.loadOrCached(
            channelId = channel.channelId,
            scope = scope,
        ) { route, body, timeoutMs ->
            withContext(Dispatchers.Default) {
                PrivChat.client.transfer(channel.channelId, route, body, timeoutMs)
            }
        }.fold(
            onSuccess = { menu -> presentBotMenuSheet(channel, menu, scope, onError) },
            onFailure = { e ->
                onError?.invoke(com.netonstream.privchat.ui.error.UserFacingError.message(e, PrivChatI18n.current.menuLoadFailed))
            },
        )
    }
}

/**
 * 机器人 transfer 回包失败 → 上屏文案。回包 message 是机器码（PRIVCHAT_* …），按码翻译；
 * 认不出就用动作文案。code / message 原文只进日志。
 */
private fun botTransferReplyError(code: Any?, message: String?, fallback: String): String {
    println("[BotMenu] transfer reply failed: code=$code message=$message")
    return com.netonstream.privchat.ui.error.PlatformErrorMessage.forServerMessage(message) ?: fallback
}

private fun presentBotMenuSheet(
    channel: ChannelListEntry,
    menu: BotMenu,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    if (menu.items.isEmpty()) {
        Toast.show(PrivChatI18n.current.menuEmpty)
        return
    }
    ActionSheet.showList(
        items = menu.items.map { ActionSheetItem(label = it.title) },
        onSelected = { _, index ->
            val item = menu.items.getOrNull(index) ?: return@showList
            dispatchBotMenuAction(item, channel, scope, onError)
        },
    )
}

/**
 * BOT_INTERACTION_SPEC §4：menu action 三类分发。
 * 严格按 spec 强约束：transfer 不入 timeline；message 走 SendMessage；web 打开 URL。
 */
private fun dispatchBotMenuAction(
    item: BotMenuItem,
    channel: ChannelListEntry,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    when (val action = item.action) {
        is BotMenuAction.Transfer -> dispatchTransferAction(item, action, channel, scope, onError)
        is BotMenuAction.Message -> dispatchMessageAction(item, action, channel, scope, onError)
        is BotMenuAction.Web -> dispatchWebAction(action, channel, scope, onError)
    }
}

private val botActionJson = Json { ignoreUnknownKeys = true }

private fun dispatchTransferAction(
    item: BotMenuItem,
    action: BotMenuAction.Transfer,
    channel: ChannelListEntry,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    if (!action.route.startsWith("bot/")) {
        onError?.invoke(PrivChatI18n.current.menuInvalidRoute.withArgs(action.route))
        return
    }
    val bodyBytes = action.body
        ?.let { botActionJson.encodeToString(JsonObject.serializer(), it).encodeToByteArray() }
        ?: ByteArray(0)
    Toast.show(PrivChatI18n.current.messageProcessing)
    scope.launch {
        val result = withContext(Dispatchers.Default) {
            PrivChat.client.transfer(channel.channelId, action.route, bodyBytes, 0u)
        }
        result.fold(
            onSuccess = { reply ->
                if (reply.isOk) {
                    val preview = reply.data.takeIf { it.isNotEmpty() }
                        ?.decodeToString()
                        ?.takeIf { it.length <= 200 }
                    Toast.success(preview ?: PrivChatI18n.current.menuActionDone)
                } else {
                    onError?.invoke(botTransferReplyError(reply.code, reply.message, PrivChatI18n.current.menuInvokeFailed))
                }
            },
            onFailure = { e ->
                onError?.invoke(com.netonstream.privchat.ui.error.UserFacingError.message(e, PrivChatI18n.current.menuInvokeFailed))
            },
        )
    }
}

private fun dispatchMessageAction(
    item: BotMenuItem,
    action: BotMenuAction.Message,
    channel: ChannelListEntry,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    val text = action.text.ifBlank {
        onError?.invoke(PrivChatI18n.current.menuEmptyContent.withArgs(item.id))
        return
    }
    // BOT_INTERACTION_SPEC §5.1：from_menu / menu_item_id / command 必须透传到
    // SendMessageRequest.metadata；这里走 extraJson 进入 SDK，server 持久化后
    // 由 application 端 BotMessageEventHandler 解析。
    val extra = buildJsonObject {
        put("from_menu", JsonPrimitive(true))
        put("menu_item_id", JsonPrimitive(item.id))
        action.metadata?.forEach { (k, v) -> put(k, v) }
    }
    val options = SendMessageOptions(
        extraJson = botActionJson.encodeToString(JsonObject.serializer(), extra),
    )
    scope.launch {
        val result = withContext(Dispatchers.Default) {
            PrivChat.client.sendText(
                channel.channelId,
                channel.channelType,
                text,
                options,
            )
        }
        result.onFailure { e ->
            onError?.invoke(com.netonstream.privchat.ui.error.UserFacingError.message(e, PrivChatI18n.current.messageSendFailed))
        }
    }
}

private fun dispatchWebAction(
    action: BotMenuAction.Web,
    channel: ChannelListEntry,
    scope: kotlinx.coroutines.CoroutineScope,
    onError: ((String) -> Unit)?,
) {
    if (!action.url.startsWith("https://")) {
        // BOT_INTERACTION_SPEC §8.2：v1 强制 HTTPS。
        onError?.invoke(PrivChatI18n.current.linkHttpsOnly)
        return
    }
    val prefetch = action.prefetchSignedUrlRoute
    if (prefetch.isNullOrBlank()) {
        if (!ExternalLinkBridge.openUri(action.url)) {
            onError?.invoke(PrivChatI18n.current.linkOpenFailed)
        }
        return
    }
    if (!prefetch.startsWith("bot/")) {
        onError?.invoke(PrivChatI18n.current.menuInvalidRoute.withArgs(prefetch))
        return
    }
    // 先走 transfer 拿一次性 signed URL（reply.data 是 JSON {"url": "..."}）。
    Toast.show(PrivChatI18n.current.menuPreparing)
    scope.launch {
        val result = withContext(Dispatchers.Default) {
            PrivChat.client.transfer(channel.channelId, prefetch, ByteArray(0), 0u)
        }
        result.fold(
            onSuccess = { reply ->
                if (!reply.isOk) {
                    onError?.invoke(botTransferReplyError(reply.code, reply.message, PrivChatI18n.current.menuSignFailed))
                    return@fold
                }
                val signed = runCatching {
                    botActionJson
                        .parseToJsonElement(reply.data.decodeToString())
                        .jsonObject["url"]
                        ?.jsonPrimitive
                        ?.contentOrNull
                }.getOrNull()
                val target = signed?.takeIf { it.startsWith("https://") } ?: action.url
                if (!ExternalLinkBridge.openUri(target)) {
                    onError?.invoke(PrivChatI18n.current.linkOpenFailed)
                }
            },
            onFailure = { e ->
                onError?.invoke(com.netonstream.privchat.ui.error.UserFacingError.message(e, PrivChatI18n.current.menuPrepareLinkFailed))
            },
        )
    }
}

/**
 * 聊天页面
 *
 * 直接使用 SDK 的数据类型
 *
 * @param channel 频道信息（SDK 类型）
 * @param onBack 返回回调
 * @param onProfileClick 点击频道详情回调
 * @param modifier Modifier
 */
@Composable
fun MessagePage(
    channel: ChannelListEntry,
    onBack: () -> Unit,
    onProfileClick: () -> Unit = {},
    /** 会话内搜索：从「…」菜单进入，上层 push GlobalSearch(scopeChannel=当前会话)。 */
    onSearchMessages: (() -> Unit)? = null,
    onAvatarClick: ((ULong) -> Unit)? = null,
    networkStatusBar: (@Composable () -> Unit)? = null,
    onLoadMessages: (suspend (ULong, Int) -> Result<List<MessageEntry>>)? = null,
    /** 上滑到顶加载更早历史（SDK-HISTORY-5）。入参=(channelId, channelType, 当前最早一条
     *  server_message_id)；返回 (本次加载数, 服务端是否还有更早)。SDK 已持久化 gap 并回填本地、
     *  prepend 到时间线；此处只驱动触发 + 停止条件。缺省=不启用历史翻页。 */
    onLoadOlder: (suspend (ULong, Int, ULong) -> Result<Pair<Int, Boolean>>)? = null,
    onMarkRead: (suspend (ULong, Int) -> Result<Unit>)? = null,
    onSendText: (suspend (ULong, Int, String) -> Result<ULong>)? = null,
    // 附件发送回调：在 picker 返回、准备阶段开始时调用 `onPrepStart(label)` 弹出全屏 loading。
    onSendImage: (suspend (ULong, Int, onPrepStart: (String) -> Unit) -> Result<ULong>)? = null, // 相册
    onSendCamera: (suspend (ULong, Int, onPrepStart: (String) -> Unit) -> Result<ULong>)? = null, // 相机
    onSendFile: (suspend (ULong, Int, onPrepStart: (String) -> Unit) -> Result<ULong>)? = null,
    onVoiceStart: (() -> Boolean)? = null,
    onVoiceCancel: (() -> Unit)? = null,
    /**
     * 当前输入音量 0..1，录音浮层的波形靠它。
     *
     * 由宿主传进来而不是这里直接读录音器：录音器住在 app 层（平台实现），privchat-ui
     * 不依赖它，反过来才对。
     */
    voiceAmplitude: (() -> Float)? = null,
    onSendVoice: (suspend (ULong, Int, durationMs: Long) -> Result<ULong>)? = null,
    onRequestForward: ((MessageEntry) -> Unit)? = null,
    onReportMessage: ((MessageEntry) -> Unit)? = null,
    onVideoPreview: ((MessageEntry) -> Unit)? = null,
    onImagePreview: ((MessageEntry) -> Unit)? = null,
    // Money Message（PLATFORM-only）：非空才在 + 菜单显示入口；BUILTIN 传 null 隐藏。
    // 宿主(App) money-first：先 platform /app/red-packet|money-transfer/send，再 SDK 发消息。
    onRedPacket: (() -> Unit)? = null,
    onMoneyTransfer: (() -> Unit)? = null,
    // 点红包卡片（传 redPacketId）→ 宿主打开红包详情/领取。null=只读降级。
    onRedPacketClick: ((String) -> Unit)? = null,
    // 点转账卡片（传 transferId）→ 宿主打开转账详情。
    onMoneyTransferClick: ((String) -> Unit)? = null,
    /** 点消息里服务端附带的页面链接（如任务标题）→ 宿主按 route 打开对应页面。null=链接不可点。 */
    onPageLinkClick: ((com.netonstream.privchat.ui.models.MessagePageLink) -> Unit)? = null,
    onError: ((String) -> Unit)? = null,
    /** 搜索命中跳转：以该 server_message_id 为锚打开会话（spec §5 jump-to-message） */
    initialFocusMessageId: ULong? = null,
    /**
     * 当前登录用户的头像模型（AvatarStore 产出，与「我」页同一个来源）。
     *
     * 由调用方传入而不是这里自己拼：CurrentUserStore / AvatarStore 在 app 层，
     * privchat-ui 拿不到。传 null 时退回首字母兜底。
     */
    selfAvatar: com.netonstream.privchat.ui.avatar.AvatarModel? = null,
    modifier: Modifier = Modifier,
) {
    val strings = PrivChatI18n.strings
    // This page's own conversation, not PrivChat.messages: that slot holds only the foreground
    // conversation, and another chat page opening or closing above this one rewrites it.
    val messages by remember(channel.channelId) {
        PrivChat.messagesByChannel
            .map { it[channel.channelId].orEmpty() }
            .distinctUntilChanged()
    }.collectAsState(initial = PrivChat.cachedMessages(channel.channelId))
    val messageReactions by PrivChat.messageReactions.collectAsState()
    val currentUserId by PrivChat.currentUserId.collectAsState()
    val presences by PrivChat.presences.collectAsState()
    val peerReadPtsMap by PrivChat.peerReadPtsByChannel.collectAsState()
    val peerReadPts = peerReadPtsMap[channel.channelId]
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val runtimeEnv = LocalRuntimeEnvironment.current
    val sortedMessages = messages
    // REPLY_SPEC §4.3：按 server_message_id 建立索引，引用气泡渲染时 O(1) 定位原消息。
    val messagesByServerId = remember(sortedMessages) {
        val map = HashMap<String, MessageEntry>(sortedMessages.size)
        for (m in sortedMessages) {
            val sid = m.serverMessageId ?: continue
            map[sid.toString()] = m
        }
        map
    }
    // 红包卡片实时状态：扫描会话内的领取/抢完/过期系统消息，推导每个红包的展示态。
    // 2=已抢完/过期、1=当前用户已领取；无匹配=0（可领取，回退卡片快照）。卡片据此显示「已领取/已被抢完」。
    val redPacketStatusMap = remember(sortedMessages, currentUserId) {
        val map = HashMap<String, Int>()
        val myId = currentUserId?.toString()
        for (m in sortedMessages) {
            val p = m.parsedContent
            if (p.type != MessageType.SYSTEM) continue
            val tpl = p.systemTemplate ?: continue
            val rpId = p.systemRefs?.firstOrNull { it.type == "red_packet" }?.targetId ?: continue
            when {
                // i18n-exempt: 匹配服务端下发的系统消息模板，不是展示文案。
                // 🔴 服务端目前把红包系统消息发成中文散文（privchat-protocol
                // notification.rs 直接拼「红包已被抢完」），所以这里只能按中文子串
                // 反推状态。服务端改成发模板 key 之前，这段没法做对。
                tpl.contains("抢完") || tpl.contains("过期") -> map[rpId] = 2 // i18n-exempt: 服务端模板
                tpl.contains("领取") -> { // i18n-exempt: 同上,匹配服务端模板
                    val claimer = p.systemRefs?.firstOrNull { it.type == "user" }?.targetId
                    if (myId != null && claimer == myId && (map[rpId] ?: 0) < 1) map[rpId] = 1
                }
            }
        }
        map
    }
    // peer_user_id 由 channel 同步直接下发并持久化到 channel row，UI 直接读取，
    // 不再回退 channel_member / dmPeerUserId() 推断。
    val peerUserId = channel.peerUserId
    // BOT_INTERACTION_SPEC §3.1：私聊对端 user_type ∈ {1=System, 2=Bot} 时显示菜单入口。
    // peerUserType 异步解析（getUserProfileLocalFirst → 本地优先，未知再拉服务端）。
    var peerUserType by remember(channel.channelId) { mutableStateOf<Short?>(null) }
    // 从预览页返回时页面会重新组合，这里不能一律从「未定位」开始——否则又会滚到底部，
    // 把用户翻了几十页的位置冲掉。有记忆就直接认为已定位，由下面的恢复效果落位。
    val scrollMemory = LocalChatScrollMemory.current
    val scrollDensity = LocalDensity.current.density
    val restoredPosition = remember(channel.channelId) {
        if (initialFocusMessageId == null) scrollMemory.restore(channel.channelId) else null
    }
    var scrollRestored by remember(channel.channelId) { mutableStateOf(false) }
    var initialPositioned by remember(channel.channelId) { mutableStateOf(restoredPosition != null) }
    // spec §5：跳转模式下抑制"初始滚到底部"，直到 focus 定位完成或降级——否则
    // around 回灌 messages 触发的初始滚底会把 anchor 定位冲掉（消息多的会话尤其明显）。
    var jumpPending by remember(channel.channelId) { mutableStateOf(initialFocusMessageId != null) }
    var hasInitialLoadCompleted by remember(channel.channelId) { mutableStateOf(false) }
    // 输入文本
    val editorMemory = LocalChatEditorMemory.current
    val recovered = remember(channel.channelId) { editorMemory?.consume(channel.channelId) }
    var inputText by remember(channel.channelId) {
        mutableStateOf(recovered?.text ?: PrivChat.getDraft(channel.channelId).orEmpty())
    }
    // UX-10：@ 提及选择器（仅群聊）。存的是触发符 @ 在输入文本中的下标，null 表示面板关闭；
    // 选中成员后要把这个 @ 原地换成 `@name `，所以记下标而不是记一个 Boolean。
    // mentionSpans 记录每段 `@name ` 的区间（含尾随空格），用于原子删除与回填 userId。
    var mentionAtIndex by remember(channel.channelId) { mutableStateOf<Int?>(null) }
    // 每选完一次人 +1：输入栏据此把焦点和键盘要回来。
    var composerFocusNonce by remember(channel.channelId) { mutableStateOf(0) }
    // @ 面板弹出时要主动收键盘：输入框此刻是聚焦态，不收的话面板只剩一条缝。
    val pageFocusManager = LocalFocusManager.current
    val pageKeyboardController = LocalSoftwareKeyboardController.current
    val mentionSpans = remember(channel.channelId) { mutableStateListOf<MentionSpan>() }
    // REPLY_SPEC：长按【回复】后进入回复态；onSend 发送时把 serverMessageId 透传给 SDK。
    var pendingReply by remember(channel.channelId) { mutableStateOf<MessageEntry?>(null) }
    val feedback = remember(channel.channelId) { TimelineFeedback() }
    val paging = remember(channel.channelId) { TimelinePaging<ULong>() }
    val follow = remember(channel.channelId) { TimelineFollow() }
    val active by rememberUpdatedState(LocalChatWindowActive.current)
    val historyFeedback = remember(channel.channelId) { TimelineFeedback() }
    val currentRows by rememberUpdatedState(sortedMessages)
    var nextCursor by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var requested by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var pendingFocusLocalId by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var maskReady by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var highlightMessageId by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var lastSeenLastId by remember(channel.channelId) { mutableStateOf<ULong?>(null) }

    fun installWindow(window: ChatTimelineWindow) {
        feedback.reset()
        historyFeedback.reset()
        paging.reset()
        nextCursor = window.next
        PrivChat.updateMessages(channel.channelId, window.rows)
        pendingFocusLocalId = window.anchor.id
    }

    fun requestJump(id: ULong) {
        if (!hasInitialLoadCompleted) return
        maskReady = null
        highlightMessageId = null
        pendingFocusLocalId = null
        jumpPending = true
        requested = id
    }

    LaunchedEffect(channel.channelId, requested) {
        val id = requested ?: return@LaunchedEffect
        val cached = currentRows.firstOrNull { it.serverMessageId == id }
        if (cached?.isRevoked == true) {
            jumpPending = false
            Toast.error(strings.globalSearchAnchorMissing)
        } else if (cached != null) {
            pendingFocusLocalId = cached.id
        } else {
            val window = loadChatTimelineWindow(channel.channelId, channel.channelType, id)
            if (window != null) installWindow(window) else {
                jumpPending = false
                Toast.error(strings.globalSearchAnchorMissing)
            }
        }
        requested = null
    }

    LaunchedEffect(channel.channelId, pendingFocusLocalId) {
        val id = pendingFocusLocalId ?: return@LaunchedEffect
        // Give layout and scroll acknowledgement separate time budgets.
        snapshotFlow { active }.first { it }
        val index = kotlinx.coroutines.withTimeoutOrNull(3000) {
            snapshotFlow {
                val rows = currentRows
                if (listState.layoutInfo.totalItemsCount < rows.size) -1 else rows.indexOfFirst { it.id == id }
            }.first { it >= 0 }
        }
        val visible = if (index == null) false else try {
            listState.scrollToItem(index)
            kotlinx.coroutines.withTimeoutOrNull(3000) {
                snapshotFlow { listState.layoutInfo.visibleItemsInfo.any { it.key == id.toLong() } }.first { it }
            }
        } catch (cancel: kotlinx.coroutines.CancellationException) {
            // A user drag can interrupt scrollToItem without disposing the page.
            if (pendingFocusLocalId == id) {
                pendingFocusLocalId = null
                jumpPending = false
            }
            throw cancel
        }
        if (visible == true) {
            follow.userScrolled(false, Float.MAX_VALUE)
            highlightMessageId = id
            initialPositioned = true
            lastSeenLastId = currentRows.lastOrNull()?.id
        } else Toast.error(strings.globalSearchAnchorMissing)
        pendingFocusLocalId = null
        jumpPending = false
    }
    LaunchedEffect(channel.channelId, highlightMessageId) {
        val id = highlightMessageId ?: return@LaunchedEffect
        // Visibility in lazy layout precedes composition of the actual bubble.
        // Start the hold only once the overlay has entered a frame.
        val shown = kotlinx.coroutines.withTimeoutOrNull(3000) {
            snapshotFlow { maskReady == id }.first { it }
        }
        if (shown == true && maskReady == id) delay(800)
        if (highlightMessageId == id) {
            highlightMessageId = null
            maskReady = null
        }
    }
    val allGroupMembers by PrivChat.groupMembers.collectAsState()
    val groupMembersForChannel = remember(allGroupMembers, channel.channelId) {
        if (channel.isDm) emptyList() else allGroupMembers.filter { it.channelId == channel.channelId }
    }
    // ⚠️ 必须 collect，不能只在 senderLabelOf 里读 `.value`。
    //
    // 真实时序是：消息先发布 → 用 uid 渲染出来 → 后台异步从本地 user 表查资料 →
    // 更新 knownUsers。如果没有订阅者，最后一步不会触发重组，屏幕就**永远停在 uid**，
    // 而单元测试因为总是先写 knownUsers 再断言，完全抓不到这个顺序。
    //
    // 读一下它就够了（Compose 靠读取建立依赖）——displayNameOf 内部拿的是快照，
    // 它自己没法让谁重组。
    val knownUsers by PrivChat.knownUsers.collectAsState()
    // 群消息置顶：仅群主/管理员可操作（canPin），所有成员可见置顶条。
    // 当前用户在该群的角色（role: 1=群主 2=管理员 0=成员）。
    val canPinMessages = remember(groupMembersForChannel, currentUserId, channel.isDm) {
        if (channel.isDm) false
        else groupMembersForChannel.firstOrNull { it.userId == currentUserId }
            ?.let { it.isOwner || it.isAdmin } ?: false
    }
    val pinsState = remember(channel.channelId) { GroupPinsState(channel.channelId) }
    val pinnedMessages = pinsState.messages
    val pinsHidden = pinsState.hidden
    val pinActorRole = groupMembersForChannel.firstOrNull { it.userId == currentUserId }?.role
    fun canUnpinMessage(pin: com.netonstream.privchat.sdk.dto.GroupPinnedMessageView): Boolean =
        GroupPinPolicy.canUnpin(currentUserId, pinActorRole, pin.pinnedBy,
            groupMembersForChannel.firstOrNull { it.userId == pin.pinnedBy }?.role)
    val pinnedMessageIds = remember(pinnedMessages) { pinnedMessages.map { it.messageId }.toSet() }
    // 加载/刷新置顶列表（封装供初始加载与置顶操作后调用）。
    val refreshPinnedMessages: suspend () -> Unit = refresh@{
        if (channel.isDm) return@refresh
        pinsState.refresh {
            withContext(Dispatchers.Default) { PrivChat.client.groupPinnedMessages(channel.channelId) }
        }
    }
    val groupProjectionRevision by PrivChat.groupProjectionRevision.collectAsState()
    LaunchedEffect(channel.channelId, groupProjectionRevision) {
        if (!channel.isDm) {
            while (true) {
                if (PrivChat.appInForeground) refreshPinnedMessages()
                kotlinx.coroutines.delay(30_000)
            }
        }
    }
    // Typing 节流：记录上次发送 typing 的时间戳（毫秒）
    var lastTypingSentMs by remember { mutableStateOf(0L) }
    // 当前页面是否已经上报过“正在输入”
    var typingActive by remember { mutableStateOf(false) }
    var panelMode by remember(channel.channelId) { mutableStateOf(InputPanelMode.NONE) }
    val hasOpenInputPanel = panelMode != InputPanelMode.NONE
    var voiceRecordingState by remember { mutableStateOf(VoiceRecordingState.IDLE) }
    // 媒体预处理（复制原图/生成缩略图/压缩视频/复制文件）进行中时，全屏 loading 遮罩。
    var mediaPrepBusy by remember { mutableStateOf(false) }
    var mediaPrepLabel by remember { mutableStateOf("") }
    var recordingStartMs by remember { mutableStateOf(0L) }

    // UX-7 未读分隔线：进入会话时快照 unreadCount，并在消息首次填充后锚定到首条未读的 message id。
    // 锚点只计算一次（进入会话那一瞬间）；后续收到新消息时分隔线位置保持稳定，直到退出会话。
    val initialUnreadSnapshot = remember(channel.channelId) { channel.unreadCount }
    var unreadDividerAnchorId by remember(channel.channelId) { mutableStateOf<ULong?>(null) }
    var unreadDividerAnchorResolved by remember(channel.channelId) { mutableStateOf(false) }

    // UX-8 新消息浮动气泡：用户滚到历史区时累计新消息数，点击胶囊回到底部。
    var newMsgBubbleCount by remember(channel.channelId) { mutableStateOf(0) }

    /**
     * 本机刚发出、还没在列表里露面的消息数。它们不该算进「x 条新消息」。
     *
     * 为什么要单独记一个数，而不是在消息到达时看它是谁发的：`PrivChat.messages` 是由
     * `loadMessages` 从本地库**整体重载**喂进来的，等这次重载落到 UI，自己那条消息的
     * 状态早就越过 Pending/Sending 了（真机实测：点发送后 1 秒内就已经「已送达」），
     * 按状态判会漏。按「是不是我发的」判也不行——我在另一台设备上发的消息同样是我发的，
     * 但这台设备的用户看不见它，那条**应该**提示。
     *
     * 发送这个动作只有 composer 自己知道，所以在这里记账最准：发一条加一，消息露面时
     * 抵掉一条。
     */
    var selfSendsAwaitingRender by remember(channel.channelId) { mutableStateOf(0) }

    // 60秒自动停止
    LaunchedEffect(voiceRecordingState) {
        if (voiceRecordingState == VoiceRecordingState.RECORDING) {
            delay(VOICE_MAX_DURATION_MS)
            if (voiceRecordingState != VoiceRecordingState.IDLE) {
                val durationMs = currentTimeMillis() - recordingStartMs
                voiceRecordingState = VoiceRecordingState.IDLE
                selfSendsAwaitingRender += 1
                scope.launch {
                    onSendVoice?.invoke(channel.channelId, channel.channelType, durationMs)
                    delay(50)
                    val currentMessages = PrivChat.cachedMessages(channel.channelId)
                    if (currentMessages.isNotEmpty()) {
                        listState.animateScrollToItem(currentMessages.size - 1)
                    }
                }
            }
        }
    }

    // 加载消息 + 订阅 typing 事件
    LaunchedEffect(channel.channelId) {
        println(
            "[MessagePage] initial load start: channelId=${channel.channelId} " +
                "channelType=${channel.channelType} cached=${PrivChat.cachedMessages(channel.channelId).size}",
        )
        val cachedBeforeLoad = PrivChat.cachedMessages(channel.channelId)
        if (cachedBeforeLoad.isNotEmpty()) {
            PrivChat.updateMessages(channel.channelId, cachedBeforeLoad)
        }
        PrivChat.clearChannelUnread(channel.channelId)
        if (initialFocusMessageId != null) {
            // spec §5：搜索命中跳转——先 around 回填服务端上下文，再从本地按显示排序
            // 读窗口渲染（本地重查是渲染真源）；anchor 不可见（撤回/删除/越权）时降级
            // 为常规最近窗口并提示。
            val window = loadChatTimelineWindow(channel.channelId, channel.channelType, initialFocusMessageId)
            if (window != null) {
                installWindow(window)
            } else {
                jumpPending = false // anchor 不可见，降级常规窗口 → 恢复初始滚底
                onError?.invoke(strings.globalSearchAnchorMissing)
                // 同上：降级回常规窗口时也要走 openConversation，否则锚点不可见的会话
                // 会退回纯本地读，本地为空就又是「暂无聊天内容」。
                val list = if (onLoadMessages != null) {
                    onLoadMessages.invoke(channel.channelId, channel.channelType).getOrNull()
                } else {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.openConversation(channel.channelId, channel.channelType, 50u)
                            .getOrNull()?.messages
                    }
                }
                if (list != null) PrivChat.updateMessages(channel.channelId, list)
            }
        } else {
            // local-first 快读：内存缓存为空（往下滑点进本次启动没打开过的会话）时，先用
            // 绕开网络 actor 的 getLocalTimeline 从 SQLite 瞬读渲染，别白屏等。
            //
            // 为什么必须绕开：openConversation / 纯本地读都排在 SDK 网络 actor 的命令队列里，
            // 而首屏预取扫补会在同一 actor 循环里逐个内联拉历史。扫补正打网络时，哪怕这个会话
            // 消息早已在本地库，那次本地读也排在扫补的网络 RPC 后面——表现就是「有些会话点进去
            // 要等一会儿才出历史」。getLocalTimeline 走独立存储 actor，不受此阻塞。
            if (cachedBeforeLoad.isEmpty()) {
                val localFirst = withContext(Dispatchers.Default) {
                    PrivChat.client.getLocalTimeline(channel.channelId, channel.channelType, 50u)
                        .getOrNull()
                }
                if (!localFirst.isNullOrEmpty()) {
                    PrivChat.updateMessages(channel.channelId, localFirst)
                    hasInitialLoadCompleted = true // 先让缓存内容上屏，不卡白屏
                }
            }
            // SDK-HISTORY-7：打开会话走 openConversation，不是纯本地读。
            //
            // 纯本地读时，本地没有这个会话的消息就永远显示「暂无聊天内容」——而上滑翻页
            // 救不了它：翻页要有一个已存在的锚点往前翻，一条都没有时连起点都没有。
            // openConversation 在本地为空时补一次最新窗口，本地有内容则追一次增量（catch-up）。
            val list = if (onLoadMessages != null) {
                onLoadMessages.invoke(channel.channelId, channel.channelType).getOrNull()
            } else {
                withContext(Dispatchers.Default) {
                    PrivChat.client.openConversation(channel.channelId, channel.channelType, 50u)
                        .getOrNull()?.messages
                }
            }
            if (list != null) PrivChat.updateMessages(channel.channelId, list)
        }
        println(
            "[MessagePage] initial load done: channelId=${channel.channelId} " +
                "messages=${PrivChat.cachedMessages(channel.channelId).size}",
        )
        // 加载对端已读水位（cold start）
        runCatching {
            withContext(Dispatchers.Default) {
                PrivChat.client.getPeerReadPts(channel.channelId, channel.channelType)
                    .getOrNull()
                    ?.let { PrivChat.updatePeerReadPts(channel.channelId, it) }
            }
        }
        hasInitialLoadCompleted = true
        // Conversation history owns the entry critical path. Pinned-message
        // hydration is secondary and must not occupy the serialized SDK actor
        // before openConversation has materialized the first window.
        if (!channel.isDm) {
            scope.launch { refreshPinnedMessages() }
        }
        // 标记已读
        runCatching {
            onMarkRead?.invoke(channel.channelId, channel.channelType)
                ?: withContext(Dispatchers.Default) {
                    PrivChat.client.markChannelRead(channel.channelId, channel.channelType)
                }
        }
        // 订阅频道实时状态（typing 等）
        runCatching {
            withContext(Dispatchers.Default) {
                PrivChat.client.subscribeChannel(channel.channelId, channel.channelType.toUByte())
            }
        }
        if (channel.isDm) {
            val uid = peerUserId
            if (uid != null) {
                runCatching {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.fetchPresence(listOf(uid))
                            .getOrNull()
                            ?.firstOrNull()
                            ?.let { PrivChat.updatePresence(it) }
                    }
                }
                // BOT_INTERACTION_SPEC §3.1：拉对端 user_type，决定输入栏菜单按钮是否显示。
                // 用 getUserProfileLocalFirst 而不是 listUsersByIds：前者本地没记录时会自动
                // 从 server 拉一次并 upsert 本地 users 表，避免 bot/system 等还没缓存的对端
                // 因为本地查空导致菜单按钮 / 昵称都缺失。
                runCatching {
                    withContext(Dispatchers.Default) {
                        // 会话内查看对端：来源 = 当前会话（服务端按会话成员放行）。
                        PrivChat.client.getUserProfileLocalFirst(
                            uid,
                            com.netonstream.privchat.sdk.ProfileAccessContext.Conversation(channel.channelId),
                        )
                            .getOrNull()
                            ?.let { peerUserType = it.userType }
                    }
                }
            }
        }
    }

    // 批量加载当前会话消息的 reactions（消息列表变化时增量刷新）
    val messageIdsKey = remember(messages) { messages.map { it.id } }
    LaunchedEffect(messageIdsKey) {
        if (messageIdsKey.isEmpty()) return@LaunchedEffect
        withContext(Dispatchers.Default) {
            PrivChat.client.reactionsBatch(channel.channelId, messageIdsKey)
        }.onSuccess { PrivChat.mergeMessageReactions(it) }
    }

    // 重连恢复（presence 是订阅态，不是轮询态）：server 重启 / 网络抖动后，服务端 subscribe
    // 注册表清空、对端 presence 可能错过 online 事件。客户端必须在重连后：① 重新 subscribe
    // 频道（恢复 presence_changed / typing 的 channel-published 通道）② 重新 fetch 一次对端
    // 当前 presence。不能依赖用户重新进会话。
    val connectionState by PrivChat.connectionState.collectAsState()
    // A failed edge remains visible while offline. Signal reconnection independently
    // of the in-flight request so a reconnect during suspension is not lost.
    var reconnect by remember(channel.channelId) { mutableStateOf(0L) }
    LaunchedEffect(channel.channelId, connectionState) {
        if (connectionState == ConnectionState.Connected) {
            reconnect++
            refreshPinnedMessages()
            // 频道订阅恢复（typing + presence_changed 都走 channel publish）
            runCatching {
                withContext(Dispatchers.Default) {
                    PrivChat.client.subscribeChannel(channel.channelId, channel.channelType.toUByte())
                }
            }
            if (channel.isDm) {
                val uid = peerUserId
                if (uid != null) {
                    runCatching {
                        withContext(Dispatchers.Default) {
                            PrivChat.client.fetchPresence(listOf(uid))
                                .getOrNull()
                                ?.firstOrNull()
                                ?.let { PrivChat.updatePresence(it) }
                        }
                    }
                }
            }
        }
    }

    // 低频兜底校准（非主路径）：presence 主要靠 server push presence_changed 实时更新，这里只是
    // 防御 push 丢失 / subscriber 注册漂移的弱兜底，60s 一次，不要降到 10/15s 当主机制。
    if (channel.isDm) {
        LaunchedEffect(channel.channelId) {
            while (true) {
                delay(60_000L)
                val uid = peerUserId ?: continue
                runCatching {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.fetchPresence(listOf(uid))
                            .getOrNull()
                            ?.firstOrNull()
                            ?.let { PrivChat.updatePresence(it) }
                    }
                }
            }
        }
    }

    val draftSession = remember(channel.channelId) { PrivChat.draftSession }
    // UX-9：输入变化后 400ms 防抖 flush。避免高频键入每次都穿透到 SharedPreferences / NSUserDefaults。
    // onDispose 仅在没有组合文本时兜底保存。
    // Finishing composition may leave the visible string unchanged. Re-arm the
    // debounce on that edge and check the live flag again at disposal.
    val nativeMarked = editorMemory?.nativeComposition?.collectAsState()?.value == true
    val composingDraft = nativeMarked || editorMemory?.composing(channel.channelId) == true
    LaunchedEffect(channel.channelId, inputText, composingDraft) {
        if (composingDraft) return@LaunchedEffect
        delay(400L)
        if (editorMemory?.composing(channel.channelId) == true) return@LaunchedEffect
        PrivChat.saveEditorDraft(draftSession, channel.channelId, inputText.takeIf { it.isNotBlank() })
    }

    // 保存草稿 + 取消订阅 typing 事件
    DisposableEffect(Unit) {
        PrivChat.enterChannel(channel.channelId)
        onDispose {
            if (editorMemory?.composing(channel.channelId) != true) {
                PrivChat.saveEditorDraft(draftSession, channel.channelId, inputText.takeIf { it.isNotBlank() })
            }
            // Another page may still show this conversation (chat → profile → chat). Then the
            // conversation is not being left: keep its typing state and the subscription.
            val stillOpen = PrivChat.leaveChannel(channel.channelId)
            if (!stillOpen) PrivChat.clearTyping(channel.channelId)
            if (typingActive || inputText.isNotBlank()) {
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.Default) {
                            PrivChat.client.stopTyping(channel.channelId)
                        }
                    }
                }
            }
            // 取消订阅（best-effort，fire-and-forget）
            if (!stillOpen) scope.launch {
                runCatching {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.unsubscribeChannel(channel.channelId, channel.channelType.toUByte())
                    }
                }
            }
        }
    }

    // UX-7 未读分隔线：首次获取到消息列表后，按 unreadCount 向前回推定位到首条未读，并记住 id。
    // 只解析一次；之后列表变化（新消息到达、上拉刷新）都不重算。
    LaunchedEffect(channel.channelId, sortedMessages.size) {
        if (unreadDividerAnchorResolved) return@LaunchedEffect
        if (sortedMessages.isEmpty()) return@LaunchedEffect
        if (initialUnreadSnapshot > 0 && sortedMessages.size >= initialUnreadSnapshot) {
            val firstUnreadIndex = sortedMessages.size - initialUnreadSnapshot
            unreadDividerAnchorId = sortedMessages[firstUnreadIndex].id
        }
        unreadDividerAnchorResolved = true
    }

    // 有记忆就回到原处（从图片预览返回、切走再回来）。
    LaunchedEffect(channel.channelId, sortedMessages.size) {
        val target = restoredPosition ?: return@LaunchedEffect
        if (sortedMessages.isEmpty()) return@LaunchedEffect
        if (scrollRestored) return@LaunchedEffect
        val index = target.resolve(sortedMessages.size) { sortedMessages[it].id.toLong() }
        listState.scrollToItem(index, target.offsetAt(scrollDensity))
        lastSeenLastId = sortedMessages.last().id
        if (listState.canScrollForward) follow.userScrolled(false, Float.MAX_VALUE)
        scrollRestored = true
    }

    // 持续记录当前位置：用户滚到哪儿，记到哪儿。
    LaunchedEffect(channel.channelId, scrollMemory, scrollDensity) {
        snapshotFlow {
            if (!initialPositioned || jumpPending || (restoredPosition != null && !scrollRestored)) {
                return@snapshotFlow null
            }
            val index = listState.firstVisibleItemIndex
            val key = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }?.key as? Long
                ?: return@snapshotFlow null
            Triple(index, listState.firstVisibleItemScrollOffset, key)
        }.collect { position ->
            if (position != null) {
                val (index, offset, key) = position
                scrollMemory.remember(channel.channelId, index, offset, key, scrollDensity)
            }
        }
    }

    // 不变量：最后一条消息已经在屏幕上时，绝不显示「x 条新消息」。
    //
    // 计数那处按「新消息到达的那一刻在不在底部」判断，而滚动往往发生在判断之后
    // （发送后的滚底要等一帧布局）。光靠那一处的前置判断，气泡总会有机会残留在
    // 一个已经滚到底的列表上——用户盯着自己刚发的消息，右下角却说还有新消息没看。
    // 这里按**当前**可见区兜底：位置是权威，计数只是推测。
    LaunchedEffect(channel.channelId) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisible ->
            // 条数在发射时刻现读。这个 effect 只以 channelId 为 key，会跨越许多次
            // 重组存活下去，而 `sortedMessages` 是启动那次重组捕获的那份——在协程里
            // 读它拿到的是旧长度，新消息一到就会把气泡误清。
            // 也不用 layoutInfo.totalItemsCount：它在新消息刚插入时可能还没更新
            // （同 nearBottom 那处的注释）。
            val total = PrivChat.cachedMessages(channel.channelId).size
            if (lastVisible != null && total > 0 && lastVisible >= total - 1) {
                newMsgBubbleCount = 0
                // 顺带把欠账清掉：已经在底部，没有「还没露面」的自己人了。
                // 没有这一下，一次没能落地的发送（抛在 optimistic 插入之前）会留下
                // 一笔永久欠账，把之后某条真实新消息悄悄吞掉。
                selfSendsAwaitingRender = 0
            }
        }
    }

    val editorCovered by rememberUpdatedState(com.gearui.overlay.isEditorBlockedByModal())
    var dragging by remember(channel.channelId) { mutableStateOf(false) }
    var towardEnd by remember(channel.channelId) { mutableStateOf(false) }
    fun mayFollow() = initialPositioned && !jumpPending && nextCursor == null &&
        (restoredPosition == null || scrollRestored) &&
        follow.shouldFollow(active && !editorCovered, dragging || listState.isScrollInProgress)

    // 首次进入直接定位到底部，并在定位完成前隐藏列表，避免看到"从上滚到下"。
    LaunchedEffect(channel.channelId, sortedMessages.lastOrNull()?.id, sortedMessages.size, jumpPending) {
        if (sortedMessages.isEmpty()) return@LaunchedEffect
        // Jump-to-message owns scrolling even when this page was already positioned.
        if (jumpPending) return@LaunchedEffect
        val lastIndex = sortedMessages.size - 1
        if (!initialPositioned) {
            delay(16)
            listState.scrollToItem(lastIndex)
            initialPositioned = true
            lastSeenLastId = sortedMessages[lastIndex].id
            return@LaunchedEffect
        }
        if (restoredPosition != null && !scrollRestored) return@LaunchedEffect
        if (lastSeenLastId == sortedMessages[lastIndex].id) return@LaunchedEffect
        // 收到新消息时：若用户已在底部附近（距底部 ≤ 3 条），自动滚到底部
        // 注意：用 sortedMessages.size 而非 layoutInfo.totalItemsCount，
        // 因为 layoutInfo 在新消息刚加入时可能尚未更新（stale），导致误判。
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        val nearBottom = sortedMessages.size - 1 - lastVisible <= 3
        val newLastId = sortedMessages[lastIndex].id
        if (nearBottom && mayFollow()) {
            listState.animateScrollToItem(lastIndex)
            newMsgBubbleCount = 0
        } else if (newLastId != lastSeenLastId && lastSeenLastId != null) {
            // UX-8：历史区有新消息时累加计数。
            //
            // 🔴 不统计**本机刚发出去的**那条。这里原来写着「自己发送的会随 onSend 自动
            // 滚底」，但那个假设只在已经贴着底部时成立：从历史区往上滚远之后发一条，
            // optimistic 消息插入的瞬间这个 effect 就跑了，那时列表还停在上面，
            // nearBottom 判 false 就加了一格；onSend 的滚底要等 50ms 之后才发生。
            // 结果是列表已经到底、自己发的消息就在眼前，右下角还挂着「1 条新消息」。
            //
            // 本机刚发的那几条先抵掉，剩下的才是「用户没看见的新消息」。
            // 见 [selfSendsAwaitingRender] 的说明：状态和「是不是我发的」都判不准。
            val lastSeenIdx = sortedMessages.indexOfFirst { it.id == lastSeenLastId }
            val freshCount = if (lastSeenIdx >= 0) {
                sortedMessages.size - 1 - lastSeenIdx
            } else {
                1
            }
            val consumed = minOf(selfSendsAwaitingRender, freshCount)
            if (consumed > 0) selfSendsAwaitingRender -= consumed
            val countable = freshCount - consumed
            if (countable > 0) newMsgBubbleCount += countable
        }
        lastSeenLastId = newLastId
        // 用户在会话中收到新消息时，即时上报已读
        if (hasInitialLoadCompleted) {
            runCatching {
                withContext(Dispatchers.Default) {
                    PrivChat.client.markChannelRead(channel.channelId, channel.channelType)
                }
            }
        }
    }

    // Kuikly native scrolling can bypass interactionSource. Observe without consuming
    // the pointer, before dismissing the keyboard changes the viewport.
    val intent = Modifier.pointerInput(channel.channelId) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var last = down.position
            try {
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val moved = change.position - last
                    if (kotlin.math.abs(moved.y) <= 10f) continue
                    if (!dragging && kotlin.math.abs(moved.x) >= kotlin.math.abs(moved.y)) break
                    last = change.position
                    dragging = true
                    towardEnd = moved.y < 0f
                    follow.userScrolled(false, Float.MAX_VALUE)
                }
            } finally {
                dragging = false
            }
        }
    }
    LaunchedEffect(channel.channelId, scrollDensity) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val tail = layout.visibleItemsInfo.lastOrNull()
            if (!towardEnd || dragging || jumpPending || tail == null || tail.index < currentRows.lastIndex) null
            else (tail.offset + tail.size - layout.viewportEndOffset).coerceAtLeast(0) / scrollDensity
        }.collect { distance ->
            if (distance != null) {
                follow.userScrolled(true, distance)
                if (follow.following) towardEnd = false
            }
        }
    }
    // Observe measured height, including streamed edits to the same row and the typing footer.
    val keyboardVisible = runtimeEnv.keyboard.visible
    LaunchedEffect(channel.channelId, keyboardVisible, hasOpenInputPanel, active, editorCovered) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val tail = layout.visibleItemsInfo.lastOrNull()
            Triple(layout.viewportEndOffset, tail?.key, tail?.size)
        }.collect {
            if (mayFollow() && currentRows.isNotEmpty() && listState.canScrollForward) {
                listState.scrollToItem(currentRows.size)
            }
        }
    }

    // 标题：名称部分 15 字截断；群聊在名称后追加成员数「名称 (N)」（人数不参与截断）
    val truncatedName = channel.displayName.let { if (it.length > 15) it.take(15) + "..." else it }
    // SDK ChannelListEntry.memberCount 目前无数据源(恒 0),用九宫格成员预览缓存兜底
    val groupCount = if (channel.isDm) 0
    else maxOf(channel.memberCount.toInt(), com.netonstream.privchat.ui.avatar.groupMemberPreviewCount(channel.channelId))
    val truncatedTitle = if (!channel.isDm && groupCount > 0) {
        "$truncatedName ($groupCount)"
    } else {
        truncatedName
    }
    val peerPresence = peerUserId?.let { presences[it] }

    Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (hasOpenInputPanel) {
                    // Background dismissal must not merge the whole page into one accessibility button.
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(onTap = { panelMode = InputPanelMode.NONE })
                    }
                } else {
                    Modifier
                }
            ),
    ) {
        // 顶部导航栏；点中央昵称：DM → 跳用户/好友资料（复用 onAvatarClick），群 → 群信息页（onProfileClick）
        // 右上 "…" 仍走 onProfileClick（保持原行为，作为"更多/设置"入口）
        val onTitleClick: () -> Unit = {
            if (channel.isDm) {
                peerUserId?.let { onAvatarClick?.invoke(it) }
            } else {
                onProfileClick()
            }
        }
        NavBar(
            title = "",
            useDefaultBack = true,
            onBackClick = onBack,
            titleWidget = {
                // presence 为真源：DM 标题下展示在线 / 「N 分钟前在线」相对时长（离线时用 muted 色）。
                val presenceNow = rememberPresenceClock(peerPresence)
                val presenceText = if (channel.isDm) presenceStatusText(peerPresence, strings, presenceNow) else null
                Column(
                    modifier = Modifier.clickable(onClick = onTitleClick),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = truncatedTitle,
                        style = Theme.typography.titleMedium,
                        color = Theme.colors.foreground,
                    )
                    if (presenceText != null) {
                        Text(
                            text = presenceText,
                            style = Theme.typography.label,
                            color = if (peerPresence?.isOnline == true) {
                                Theme.colors.onlineStatus
                            } else {
                                Theme.colors.mutedForeground
                            },
                        )
                    }
                }
            },
            rightWidget = {
                // 「…」菜单：搜索聊天记录（会话内）+ 聊天/群详情（原 onProfileClick 入口）。
                ContextMenu(
                    placement = PopoverPlacement.BOTTOM_RIGHT,
                    items = buildList {
                        if (onSearchMessages != null) {
                            add(
                                ContextMenuItem(
                                    label = strings.globalSearchPlaceholder,
                                    icon = Icons.magnifyingGlass,
                                    onClick = { onSearchMessages() },
                                )
                            )
                        }
                        add(
                            ContextMenuItem(
                                label = strings.chatSettingsTitle,
                                icon = Icons.info,
                                onClick = onProfileClick,
                            )
                        )
                    },
                ) { onOpen ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clickable(onClick = onOpen),
                    ) {
                        Icon(Icons.dotsThree, size = 24.dp, tint = Theme.colors.foreground)
                    }
                }
            },
        )
        networkStatusBar?.invoke()

        // 置顶条：群聊有置顶消息时展示最新一条预览；群主/管理员可一键取消置顶。
        // 所有成员可打开完整列表并定位原消息；收起仅影响本地显示。
        if (!channel.isDm && !pinsHidden && pinnedMessages.isNotEmpty()) {
            val latestPinned = pinnedMessages.first()
            val pinnedMsg = sortedMessages.firstOrNull {
                it.serverMessageId == latestPinned.messageId
            }
            PinnedMessagesBar(
                count = pinnedMessages.size,
                preview = pinnedMsg?.let {
                    strings.previewOf(it)
                } ?: strings.pinnedMessagesTitle,
                canManage = canUnpinMessage(latestPinned),
                onClose = pinsState::hide,
                onOpen = {
                    val openedPins = pinsState.selectionSnapshot()
                    ActionSheet.showList(
                        items = openedPins.map { pin ->
                            ActionSheetItem(label = sortedMessages.firstOrNull { it.serverMessageId == pin.messageId }
                                ?.let { strings.previewOf(it) } ?: strings.pinnedMessagesTitle)
                        },
                        onSelected = { _, index ->
                            val pin = openedPins.getOrNull(index)
                            if (pin != null) requestJump(pin.messageId)
                        },
                    )
                },
                onUnpin = {
                    if (canUnpinMessage(latestPinned)) scope.launch {
                        withContext(Dispatchers.Default) {
                            PrivChat.client.groupPinMessage(
                                groupId = channel.channelId,
                                channelId = channel.channelId,
                                messageId = latestPinned.messageId,
                                pinned = false,
                            )
                        }.onSuccess {
                            refreshPinnedMessages()
                            Toast.success(strings.messageUnpinSuccess)
                        }.onFailure { error ->
                            Toast.error(GroupUiError.message(error, strings.networkError))
                        }
                    }
                },
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    if (!hasInitialLoadCompleted && messages.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize())
                    } else if (messages.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyState(
                                message = strings.chatEmpty,
                            )
                        }
                    } else {
                        // UX-5 浮动日期胶囊：根据首条可见消息的日期显示；停止滚动 1.5 秒后淡出。
                        val firstVisibleIdx by remember {
                            derivedStateOf { listState.firstVisibleItemIndex }
                        }
                        val isScrolling by remember {
                            derivedStateOf { listState.isScrollInProgress }
                        }
                        var dateHeaderVisible by remember(channel.channelId) { mutableStateOf(false) }
                        LaunchedEffect(isScrolling) {
                            if (isScrolling) {
                                dateHeaderVisible = true
                            } else {
                                delay(1500)
                                dateHeaderVisible = false
                            }
                        }
                        val headerLabel = remember(firstVisibleIdx, sortedMessages) {
                            sortedMessages.getOrNull(firstVisibleIdx)
                                ?.let { Formatter.messageDateLabel(it.timestamp) }
                                .orEmpty()
                        }

                        val older by rememberUpdatedState(onLoadOlder)
                        val edge by rememberUpdatedState(remember(sortedMessages, nextCursor) {
                            nextCursor?.let { cursor -> sortedMessages.indexOfFirst { it.serverMessageId == cursor } }
                        })
                        val historyCursor by remember(channel.channelId, listState) {
                            derivedStateOf {
                                if (active && initialPositioned && hasInitialLoadCompleted && !jumpPending &&
                                    listState.firstVisibleItemIndex <= 1 && older != null
                                ) currentRows.firstNotNullOfOrNull { it.serverMessageId } else null
                            }
                        }
                        LaunchedEffect(channel.channelId) {
                            snapshotFlow {
                                historyCursor?.let { Triple(it, reconnect, historyFeedback.retryGeneration) }
                            }.collect { signal ->
                                val load = older ?: return@collect
                                val ticket = paging.begin(TimelineDirection.Older, signal?.first ?: return@collect)
                                    ?: return@collect
                                historyFeedback.start(ticket)
                                val slowHint = launch {
                                    historyFeedback.showIfSlow(ticket)
                                }
                                try {
                                    load(channel.channelId, channel.channelType, ticket.cursor).onSuccess { (_, more) ->
                                        paging.finish(ticket, more)
                                    }.onFailure {
                                        historyFeedback.fail(ticket)
                                    }
                                } finally {
                                    slowHint.cancel()
                                    historyFeedback.end(ticket)
                                    paging.cancel(ticket)
                                }
                            }
                        }
                        val atNewerEdge by remember(channel.channelId, listState) {
                            derivedStateOf {
                                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                                val boundary = edge ?: -1
                                active && !jumpPending && boundary >= 0 && last >= boundary - 1
                            }
                        }
                        LaunchedEffect(channel.channelId) {
                            snapshotFlow {
                                if (atNewerEdge) nextCursor?.let { Triple(it, reconnect, feedback.retryGeneration) }
                                else null
                            }.collect { signal ->
                                val ticket = paging.begin(TimelineDirection.Newer, signal?.first ?: return@collect)
                                    ?: return@collect
                                feedback.start(ticket)
                                val slowHint = launch {
                                    feedback.showIfSlow(ticket)
                                }
                                try {
                                    val page = loadChatTimelineWindow(channel.channelId, channel.channelType, ticket.cursor)
                                    if (page == null) {
                                        feedback.fail(ticket)
                                        return@collect
                                    }
                                    if (paging.finish(ticket, page.next != null)) {
                                        nextCursor = page.next
                                        PrivChat.updateMessages(channel.channelId, page.rows)
                                        lastSeenLastId = PrivChat.cachedMessages(channel.channelId).lastOrNull()?.id
                                    }
                                } finally {
                                    slowHint.cancel()
                                    feedback.end(ticket)
                                    paging.cancel(ticket)
                                }
                            }
                        }

                        val timeline = remember(channel.channelId, sortedMessages) {
                            TimelinePage(sortedMessages) { it.id.toLong() }
                        }
                        Timeline(
                            page = timeline,
                            footer = {
                                TypingBubble(
                                    channelId = channel.channelId,
                                    peerName = channel.displayName,
                                )
                            },
                            modifier = intent
                                .fillMaxSize()
                                .alpha(if (sortedMessages.isEmpty() || (initialPositioned && (restoredPosition == null || scrollRestored))) 1f else 0f),
                            state = listState,
                        ) { index, message ->
                            val isSelf = currentUserId?.let { message.isSelf(it) } ?: false
                            val previous = if (index > 0) sortedMessages[index - 1] else null
                            val senderDisplayName = if (!channel.isDm && !isSelf) {
                                resolveGroupMessageSenderName(
                                    message.fromUid,
                                    channel.channelId,
                                    allGroupMembers,
                                    knownUsers,
                                )
                            } else {
                                channel.displayName.ifBlank { message.fromUid.toString() }
                            }

                            // UX-11 时间合并 + UX-5 跨日分隔线（日期优先于时间）
                            MessageGroupDivider(previous = previous, current = message)

                            if (unreadDividerAnchorId == message.id && initialUnreadSnapshot > 0) {
                                UnreadDivider(count = initialUnreadSnapshot)
                            }

                            val senderMember = if (!channel.isDm && !isSelf) {
                                groupMembersForChannel.firstOrNull { it.userId == message.fromUid }
                            } else null
                            MessageRow(
                                message = message,
                                isSelf = isSelf,
                                showAvatar = !channel.isDm || !isSelf,
                                channelDisplayName = channel.displayName,
                                senderDisplayName = senderDisplayName,
                                showSenderName = !channel.isDm && !isSelf,
                                senderRole = senderMember?.role?.takeIf { it == 1 || it == 2 },
                                senderAvatarUrl = when {
                                    channel.isDm && !isSelf ->
                                        channel.avatarUrl ?: channel.peerAvatarUrl
                                    else -> senderMember?.avatar?.takeIf { it.isNotBlank() }
                                },
                                redPacketStatusOf = { redPacketStatusMap[it] ?: 0 },
                                // 只有自己撤回的文本、且还在时限内，才给「重新编辑」。
                                onReEdit = if (isSelf && message.isRevoked) {
                                    RecallDrafts.peek(message.id)?.let { original ->
                                        {
                                            val consumed = RecallDrafts.consume(message.id)
                                            if (consumed != null) {
                                                // 输入框里已经有字就接在后面，不要把用户
                                                // 正在写的东西冲掉。
                                                inputText = if (inputText.isBlank()) {
                                                    consumed
                                                } else {
                                                    inputText.trimEnd() + " " + consumed
                                                }
                                                composerFocusNonce += 1
                                            }
                                        }
                                    }
                                } else {
                                    null
                                },
                                onAvatarClick = if (!isSelf) onAvatarClick else null,
                                onPageLinkClick = onPageLinkClick?.takeIf {
                                    val target = message.pageLinks().singleOrNull()
                                    val recipient = target?.params?.get("recipient_id")
                                    target?.route != "workspace.task" || (channel.isDm && !isSelf &&
                                        (message.fromUid == 1uL || (peerUserId == message.fromUid && peerUserType?.toInt() == 3)) &&
                                        (recipient == null || recipient == currentUserId?.toString()))
                                },
                                onMentionClick = onAvatarClick?.let { open ->
                                    { userId, name ->
                                        // 名字优先，SDK 给的 userId 兜底——顺序是刻意的。
                                        //
                                        // SDK 把第 N 个 @ 配给 mentioned_user_ids 的第 N 项
                                        // （privchat-sdk message_content.rs 的 scan_entities）。
                                        // 文本里只要多一个不是提及的 `@xxx`，后面每一个 @ 都会
                                        // 错位配到别人身上——点 @张三 打开李四的资料，比复制更糟，
                                        // 因为它看起来是对的。名字是用户实际点到的那串字符，
                                        // 群成员里唯一匹配时它比位置更可信。
                                        // 同名多人 / 成员改过名 → 匹配不到，退回 userId。
                                        val byName = groupMembersForChannel
                                            .filter { it.displayName == name }
                                            .singleOrNull()
                                            ?.userId
                                        val resolved = byName ?: userId
                                        if (resolved != null) open(resolved)
                                    }
                                },
                                onAvatarLongPress = if (!channel.isDm && !isSelf) { userId, name ->
                                    val ins = appendMention(inputText, name, userId)
                                    inputText = ins.text
                                    mentionSpans.add(ins.span)
                                    mentionAtIndex = null
                                } else null,
                                peerReadPts = peerReadPts,
                                reactions = messageReactions[message.id].orEmpty(),
                                selfUserId = currentUserId,
                                selfAvatar = selfAvatar,
                                onRequestForward = onRequestForward,
                                onReportMessage = onReportMessage,
                                onVideoPreview = onVideoPreview,
                                onImagePreview = onImagePreview,
                                onRedPacketClick = onRedPacketClick,
                                onMoneyTransferClick = onMoneyTransferClick,
                                onReply = { target ->
                                    if (target.serverMessageId == null) {
                                        Toast.error(strings.messageOriginalNotSentYet)
                                    } else {
                                        pendingReply = target
                                        // 🔴 每次都要焦点，不能只在"进入回复态"时要。
                                        //
                                        // 长按菜单本身会收键盘（弹层默认如此），所以从菜单里
                                        // 点回复，键盘必须由这里还回来。而如果只看
                                        // pendingReply 从 null 变成非 null，第二次回复就没
                                        // 有变化可言——已经在回复态里再回复另一条，键盘就
                                        // 再也不回来了。
                                        composerFocusNonce += 1
                                    }
                                },
                                replyLookup = { serverId -> messagesByServerId[serverId] },
                                senderLabelOf = { uid ->
                                    when {
                                        uid == currentUserId -> strings.messageSenderSelf
                                        channel.isDm -> channel.displayName.ifBlank { uid.toString() }
                                        // 走全局唯一入口（IDENTITY_STORE_SPEC §5.2：
                                        // remark > nickname > username > uid）。
                                        // 这里曾经只查 groupMembersForChannel，发言人不在
                                        // 已加载的成员列表里就直接显示 uid——而 user 实体
                                        // 同步维护的那张表里其实有他的名字，只是没人去读。
                                        else -> resolveGroupMessageSenderName(
                                            uid,
                                            channel.channelId,
                                            allGroupMembers,
                                            knownUsers,
                                        )
                                    }
                                },
                                onReplyClick = ::requestJump,
                                isHighlighted = highlightMessageId == message.id,
                                onHighlightFrame = { if (highlightMessageId == it) maskReady = it },
                                canPin = canPinMessages,
                                isPinned = pinnedMessageIds.contains(message.serverMessageId),
                                canUnpin = pinnedMessages.firstOrNull { it.messageId == message.serverMessageId }
                                    ?.let(::canUnpinMessage) ?: false,
                                onPinMessage = { target, pin ->
                                    val serverId = target.serverMessageId
                                    if (serverId == null) {
                                        Toast.error(strings.messageOriginalNotSentYet)
                                    } else if (canPinMessages && (pin || pinnedMessages.firstOrNull {
                                            it.messageId == serverId
                                        }?.let(::canUnpinMessage) == true)) {
                                        scope.launch {
                                            withContext(Dispatchers.Default) {
                                                // 群聊 channelId == groupId（同值）。
                                                PrivChat.client.groupPinMessage(
                                                    groupId = channel.channelId,
                                                    channelId = channel.channelId,
                                                    messageId = serverId,
                                                    pinned = pin,
                                                )
                                            }.onSuccess {
                                                refreshPinnedMessages()
                                                Toast.success(
                                                    if (pin) strings.messagePinSuccess
                                                    else strings.messageUnpinSuccess
                                                )
                                            }.onFailure { error ->
                                                Toast.error(GroupUiError.message(error, strings.networkError))
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        if (voiceRecordingState == VoiceRecordingState.IDLE) {
                            if (historyCursor != null) {
                                PagingHint(historyFeedback, strings, history = true) {
                                    historyFeedback.retry(historyCursor)
                                }
                            }
                            if (atNewerEdge) {
                                PagingHint(feedback, strings, history = false) {
                                    if (atNewerEdge) feedback.retry(nextCursor)
                                }
                            }
                        }
                        if (dateHeaderVisible && headerLabel.isNotBlank() && (historyCursor == null || !historyFeedback.visible)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 8.dp),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                FloatingDateHeader(label = headerLabel)
                            }
                        }
                    }
                }
            }
            // UX-8 新消息浮动气泡：用户在历史区时显示于右下角，点击回到底部。
            if (newMsgBubbleCount > 0 && voiceRecordingState == VoiceRecordingState.IDLE) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 16.dp, bottom = 12.dp),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    NewMessagesBubble(
                        count = newMsgBubbleCount,
                        onClick = {
                            scope.launch {
                                if (sortedMessages.isNotEmpty()) {
                                    follow.returnToEnd()
                                    listState.animateScrollToItem(sortedMessages.size - 1)
                                }
                                newMsgBubbleCount = 0
                            }
                        },
                    )
                }
            }
            // 录音浮层（覆盖在消息列表上方）
            if (voiceRecordingState != VoiceRecordingState.IDLE) {
                VoiceRecordingOverlay(
                    recordingState = voiceRecordingState,
                    amplitude = voiceAmplitude,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // REPLY_SPEC §4.1：回复态窄条，锚定在输入栏上方；右侧 × 清除。
        pendingReply?.let { reply ->
            ReplyBar(
                message = reply,
                channelDisplayName = channel.displayName,
                onDismiss = { pendingReply = null },
            )
        }

        // UX-10：@ 提及选择器（仅群聊）。
        //
        // 从"输入栏上方一块 220dp 的内联列表"改成微信式底部面板：面板自带搜索与分组，
        // 打开时先收键盘——键盘不收的话，面板与键盘会一起占掉整屏，列表只剩一条缝。
        if (!channel.isDm) {
            val atIndex = mentionAtIndex
            val mentionCandidates = remember(groupMembersForChannel, currentUserId) {
                groupMembersForChannel.filter { it.userId != currentUserId }
            }
            LaunchedEffect(atIndex != null) {
                if (atIndex != null) {
                    pageFocusManager.clearFocus(force = true)
                    pageKeyboardController?.hide()
                }
            }
            MentionPickerSheet(
                visible = atIndex != null && mentionCandidates.isNotEmpty(),
                members = mentionCandidates,
                // 与置顶同一个判据：群主/管理员。服务端对 @全体成员 也是这么判的。
                allowMentionAll = canPinMessages,
                onPickAll = {
                    val idx = atIndex
                    if (idx != null) {
                        // 没有 userId，所以不记 MentionSpan：这条提及的载体就是文本本身
                        // （服务端按 `@全体成员` / `@all` / `@everyone` 认它）。
                        inputText = replaceMentionTriggerWithText(
                            inputText,
                            idx,
                            "@" + strings.mentionPickerAll + " ",
                        )
                    }
                    mentionAtIndex = null
                    composerFocusNonce += 1
                },
                onDismiss = { mentionAtIndex = null },
                onPick = { picked ->
                    // 第一个替换掉输入框里已经敲下的 `@查询串`，其余追加在后面。
                    var text = inputText
                    picked.forEachIndexed { index, member ->
                        val ins = if (index == 0 && atIndex != null) {
                            replaceMentionTrigger(text, atIndex, member.displayName, member.userId)
                        } else {
                            appendMention(text, member.displayName, member.userId)
                        }
                        text = ins.text
                        mentionSpans.add(ins.span)
                    }
                    inputText = text
                    mentionAtIndex = null
                    composerFocusNonce += 1
                },
            )
        }

        // 输入框
        MessageInputBar(
            channelId = channel.channelId,
            recovered = recovered,
            onCall = com.netonstream.privchat.ui.call.rememberChatCallAction(channel.channelId, channel.displayName,
                channel.peerAvatarUrl?.takeIf { it.isNotBlank() } ?: channel.avatarUrl.orEmpty()),
            text = inputText,
            onTextChange = { rawNewText ->
                // UX-10：把用户编辑与已有 mention 区间做 diff 合并——触碰到任一 span 时整段抹除，
                // 其它编辑保持不变；等价于 WeChat 的"pill 原子删除"但不需要富文本输入。
                // 🔴 先把旧文本抓在手里：inputText 是 state，赋值之后再读就是新值，
                // 拿它跟 newText 比等于自己跟自己比，"这次改了什么"就永远算不出来。
                val previousText = inputText
                val (newText, newSpans) = resolveMentionEdit(previousText, rawNewText, mentionSpans.toList())
                inputText = newText
                if (newSpans != mentionSpans.toList()) {
                    mentionSpans.clear()
                    mentionSpans.addAll(newSpans)
                }
                // 面板只由"刚敲下的那个 @"打开；已经开着时不重算，编辑交给面板自己的搜索框。
                if (mentionAtIndex == null) {
                    mentionAtIndex = MentionQuery.triggerIndex(previousText, newText, channel.isDm)
                }
                // 节流发送 typing：文本非空且距离上次发送超过 1 秒（与接收侧 5s 过期窗口对齐，
                // 确保用户持续输入时对端始终能收到心跳，不会因中间某次发送被延迟而误判停止）
                if (newText.isNotBlank()) {
                    val now = currentTimeMillis()
                    if (now - lastTypingSentMs > 1_000L) {
                        lastTypingSentMs = now
                        typingActive = true
                        scope.launch {
                            runCatching {
                                withContext(Dispatchers.Default) {
                                    PrivChat.client.sendTyping(channel.channelId)
                                }
                            }
                        }
                    }
                } else if (typingActive) {
                    typingActive = false
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.Default) {
                                PrivChat.client.stopTyping(channel.channelId)
                            }
                        }
                    }
                }
            },
            panelMode = panelMode,
            onPanelModeChange = { panelMode = it },
            initialVoiceMode = PrivChat.getVoiceMode(channel.channelId),
            onVoiceModeChange = { PrivChat.saveVoiceMode(channel.channelId, it) },
            voiceRecordingState = voiceRecordingState,
            onVoiceRecordStart = {
                val canRecord = onVoiceStart?.invoke() ?: true
                if (canRecord) {
                    recordingStartMs = currentTimeMillis()
                    voiceRecordingState = VoiceRecordingState.RECORDING
                }
            },
            onVoiceRecordZoneChange = { inCancel ->
                if (voiceRecordingState != VoiceRecordingState.IDLE) {
                    voiceRecordingState = if (inCancel) VoiceRecordingState.CANCEL_ZONE
                                         else VoiceRecordingState.RECORDING
                }
            },
            onVoiceRecordEnd = {
                val durationMs = currentTimeMillis() - recordingStartMs
                voiceRecordingState = VoiceRecordingState.IDLE
                if (durationMs >= VOICE_MIN_DURATION_MS) {
                    selfSendsAwaitingRender += 1
                    scope.launch {
                        onSendVoice?.invoke(channel.channelId, channel.channelType, durationMs)
                        delay(50)
                        val currentMessages = PrivChat.cachedMessages(channel.channelId)
                        if (currentMessages.isNotEmpty()) {
                            listState.animateScrollToItem(currentMessages.size - 1)
                        }
                    }
                }
            },
            onVoiceRecordCancel = {
                voiceRecordingState = VoiceRecordingState.IDLE
                onVoiceCancel?.invoke()
            },
            systemSafeAreaBottom = runtimeEnv.safeArea.bottom,
            keyboardHeight = runtimeEnv.keyboard.height,
            onPickImage = {
                panelMode = InputPanelMode.NONE
                selfSendsAwaitingRender += 1
                scope.launch {
                    try {
                        val result = onSendImage?.invoke(channel.channelId, channel.channelType) { label ->
                            if (label.isEmpty()) {
                                // SDK 告知文件+缩略图已就绪，关掉 loading；紧随其后的 DB 写入会 emit 气泡。
                                mediaPrepBusy = false
                            } else {
                                mediaPrepLabel = label
                                mediaPrepBusy = true
                            }
                        }
                        result?.onFailure { e ->
                            val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                            if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                                onError?.invoke(message)
                            }
                        }
                    } catch (e: Exception) {
                        val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                        if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                            onError?.invoke(message)
                        }
                    } finally {
                        mediaPrepBusy = false
                    }
                }
            },
            onPickCamera = {
                panelMode = InputPanelMode.NONE
                scope.launch {
                    try {
                        val result = onSendCamera?.invoke(channel.channelId, channel.channelType) { label ->
                            if (label.isEmpty()) {
                                mediaPrepBusy = false
                            } else {
                                mediaPrepLabel = label
                                mediaPrepBusy = true
                            }
                        }
                        result?.onFailure { e ->
                            val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                            if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                                onError?.invoke(message)
                            }
                        }
                    } catch (e: Exception) {
                        val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                        if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                            onError?.invoke(message)
                        }
                    } finally {
                        mediaPrepBusy = false
                    }
                }
            },
            onPickFile = {
                panelMode = InputPanelMode.NONE
                selfSendsAwaitingRender += 1
                scope.launch {
                    try {
                        val result = onSendFile?.invoke(channel.channelId, channel.channelType) { label ->
                            if (label.isEmpty()) {
                                mediaPrepBusy = false
                            } else {
                                mediaPrepLabel = label
                                mediaPrepBusy = true
                            }
                        }
                        result?.onFailure { e ->
                            val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                            if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                                onError?.invoke(message)
                            }
                        }
                    } catch (e: Exception) {
                        val message = com.netonstream.privchat.ui.error.UserFacingError.message(e, strings.networkError)
                        if (!message.contains("cancel", ignoreCase = true) && // i18n-exempt: 匹配系统取消提示
                                !message.contains("取消") // i18n-exempt: 匹配系统取消提示
                            ) {
                            onError?.invoke(message)
                        }
                    } finally {
                        mediaPrepBusy = false
                    }
                }
            },
            onLocation = {
                scope.launch {
                    com.netonstream.privchat.ui.platform.LocationUiBridge.pickAndSend
                        ?.invoke(channel.channelId, channel.channelType)
                        ?.onFailure { error ->
                            if (error !is kotlinx.coroutines.CancellationException) {
                                onError?.invoke(com.netonstream.privchat.ui.error.UserFacingError.message(error, strings.networkError))
                            }
                        }
                }
            },
            onSticker = { payload ->
                val catalog = com.netonstream.privchat.ui.sticker.StickerUiBridge.catalog
                val session = catalog?.session ?: throw CancellationException("sticker session ended")
                val result = com.netonstream.privchat.ui.sticker.withStickerSendReservation(
                    reserve = { selfSendsAwaitingRender += 1 },
                    release = { selfSendsAwaitingRender = (selfSendsAwaitingRender - 1).coerceAtLeast(0) },
                ) {
                    withContext(Dispatchers.Default) {
                        if (catalog.session != session) throw CancellationException("sticker session changed")
                        PrivChat.client.sendSticker(channel.channelId, channel.channelType, payload)
                    }
                }
                if (result.isSuccess) scope.launch {
                    delay(50)
                    val count = PrivChat.cachedMessages(channel.channelId).size
                    if (count > 0) listState.animateScrollToItem(count - 1)
                }
                result
            },
            onRedPacket = { onRedPacket?.invoke() },
            onMoneyTransfer = { onMoneyTransfer?.invoke() },
            moneyEnabled = onRedPacket != null,
            onContact = {
                onError?.invoke(strings.featureContactComingSoon)
            },
            onSend = {
                if (inputText.isNotBlank()) {
                    // 记一笔：这条马上会出现在列表末尾，别把它算成「新消息」。
                    selfSendsAwaitingRender += 1
                    val text = inputText
                    val replyTargetServerId = pendingReply?.serverMessageId
                    val mentionUserIds = mentionSpans.map { it.userId }.distinct()
                    val needOptions = replyTargetServerId != null || mentionUserIds.isNotEmpty()
                    inputText = ""
                    mentionAtIndex = null
                    mentionSpans.clear()
                    pendingReply = null
                    // UX-9：成功调用发送路径后立刻清掉持久草稿；onDispose 只在退出会话时兜底。
                    PrivChat.saveEditorDraft(draftSession, channel.channelId, null)
                    if (typingActive) {
                        typingActive = false
                        scope.launch {
                            runCatching {
                                withContext(Dispatchers.Default) {
                                    PrivChat.client.stopTyping(channel.channelId)
                                }
                            }
                        }
                    }
                    scope.launch {
                        try {
                            // 仅当带回复 / @ 时走 options 路径（SDK 直接发，不经 onSendText 拦截）。
                            // sendTextMessage 内部会先插入 optimistic 消息到 UI，再异步 FFI
                            val result = if (needOptions) {
                                withContext(Dispatchers.Default) {
                                    PrivChat.client.sendText(
                                        channel.channelId,
                                        channel.channelType,
                                        text,
                                        com.netonstream.privchat.sdk.dto.SendMessageOptions(
                                            inReplyToMessageId = replyTargetServerId,
                                            mentions = mentionUserIds,
                                        ),
                                    )
                                }
                            } else {
                                onSendText?.invoke(channel.channelId, channel.channelType, text)
                                    ?: withContext(Dispatchers.Default) {
                                        PrivChat.client.sendText(channel.channelId, channel.channelType, text)
                                    }
                            }
                            result.onFailure { error ->
                                // 取消不是错误（用户发送中途离开页面），原始异常文本也不上屏。
                                if (UserFacingError.isCancellation(error)) return@onFailure
                                onError?.invoke(
                                    UserFacingError.message(error, strings.messageSendFailed)
                                )
                            }
                        } catch (_: CancellationException) {
                            // 用户在发送过程中离开页面，scope 被取消，忽略即可
                        } catch (e: Exception) {
                            if (!UserFacingError.isCancellation(e)) {
                                onError?.invoke(
                                    UserFacingError.message(e, strings.messageSendFailed)
                                )
                            }
                        }
                    }
                    // optimistic 消息已同步插入 UI，等一帧布局后滚动
                    scope.launch {
                        delay(50)
                        val currentMessages = PrivChat.cachedMessages(channel.channelId)
                        val lastIndex = (currentMessages.size - 1).coerceAtLeast(0)
                        if (currentMessages.isNotEmpty()) {
                            listState.animateScrollToItem(lastIndex)
                        }
                    }
                }
            },
            replyPending = pendingReply != null,
            focusRequestNonce = composerFocusNonce,
            // BOT_INTERACTION_SPEC §3.1：DM 对端 user_type ∈ {1=System, 2=Bot} 时显示菜单按钮。
            showMenuButton = channel.isDm
                && peerUserType?.let { it == 1.toShort() || it == 2.toShort() } == true,
            onMenuClick = {
                showBotMenu(
                    channel = channel,
                    scope = scope,
                    onError = onError,
                )
            },
        )
    }
    Dialog.Host(visible = mediaPrepBusy, dismissOnOutside = false) {
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            com.gearui.components.loading.Loading(
                text = mediaPrepLabel.ifBlank { strings.messageProcessing },
            )
        }
    }
    com.netonstream.privchat.ui.effect.ChatEffectUiBridge.coordinator?.let { effects ->
        val activeEffect by effects.active.collectAsState()
        if (activeEffect?.channelId == channel.channelId.toString() && !mediaPrepBusy) {
            com.netonstream.privchat.ui.effect.ChatEffectOverlay(effects, Modifier.fillMaxSize())
        }
    }
    // UX-3 / UX-4：文本内联实体点击后的 ActionSheet 通过全局单例弹出，
    // 必须有一个 Host 挂载在页面根部才能接收显示请求。
    }
}

/**
 * 群消息气泡上方的发送者名字。
 *
 * 成员存在时直接消费 SDK 的 canonical [GroupMemberEntry.displayName]。只有旧缓存或同步尚未
 * 给出成员投影时，才使用 user 投影兼容兜底；这里不再复制群内 alias/nickname 规则。
 *
 * 原实现只在 [members] 里找,找不到就直接 `userId.toString()`。那份列表是
 * 「**已加载的**群成员」,不是「群成员」:群成员是分页拉的,589 人的群里绝大多数
 * 发言人都不在里面,屏幕上就是一片 uid。而他们的昵称其实一直躺在本地 user 表
 * ([users])里 —— 只是没有任何代码去读。
 *
 * **两个快照都由调用方传入,不在函数里读全局。** 这样 Compose 才能真正建立依赖:
 * 资料是异步到齐的(消息先渲染成 uid,随后 user 表查询返回),如果这里偷偷读
 * `PrivChat.knownUsers.value`,更新到来时不会触发重组,界面就永远停在 uid ——
 * 而单测因为总是先写状态再断言,恰恰抓不到这个时序。
 */
internal fun resolveGroupMessageSenderName(
    userId: ULong,
    channelId: ULong,
    members: List<GroupMemberEntry>,
    users: Map<ULong, UserProfileSnapshot>,
): String {
    val member = members.firstOrNull { it.userId == userId && it.channelId == channelId }
    member?.displayName?.takeIf { it.isNotBlank() }?.let { return it }
    val profile = users[userId]
    return UserDisplay.of(
        username = profile?.username?.takeUnless { it == userId.toString() },
        nickname = profile?.nickname,
        userId = userId.toLong(),
        userType = profile?.userType,
    )
}

/**
 * 群置顶消息条：最新预览、完整列表入口及独立的本地收起。
 * 群主/管理员（[canManage]）可点右侧图标一键取消置顶；普通成员只读。
 */
@Composable
fun PinnedMessagesBar(
    count: Int,
    preview: String,
    canManage: Boolean,
    onUnpin: () -> Unit,
    onOpen: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = Theme.colors
    val strings = PrivChatI18n.strings
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .testTag(PinTestTags.Bar)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.bookmarkSimple.filled, size = IconSizes.Default.sm, tint = colors.primary)
        HorizontalSpacer(8.dp)
        Column(modifier = Modifier.weight(1f).testTag(PinTestTags.Open).clickable(onClick = onOpen)) {
            Text(
                text = if (count > 1) "${strings.pinnedMessagesTitle} ($count)" else strings.pinnedMessagesTitle,
                style = Theme.typography.label,
                color = colors.primary,
            )
            Text(
                text = preview,
                modifier = Modifier.appleEmoji(),
                style = Theme.typography.bodySmall,
                color = colors.foreground,
                maxLines = 1,
            )
        }
        if (canManage) {
            HorizontalSpacer(8.dp)
            PressableFeedback(onClick = onUnpin, modifier = Modifier.testTag(PinTestTags.Unpin)) { Text(text = strings.messageUnpin) }
        }
        PressableFeedback(onClick = onClose, modifier = Modifier.testTag(PinTestTags.Hide)) {
            Icon(Icons.x, size = IconSizes.Default.sm, tint = colors.mutedForeground)
        }
    }
}

@Composable
private fun DmPresenceStatus(
    presence: PresenceEntry?,
) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    val statusText = presenceStatusText(presence, strings, rememberPresenceClock(presence))
    val statusColor = if (presence?.isOnline == true) colors.onlineStatus else colors.offlineStatus

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (statusText != null) {
            Text(
                text = statusText,
                style = Theme.typography.label,
                color = statusColor,
            )
        }
    }
}

/**
 * 「N 分钟前在线」相对的「现在」。现在在走，文案就得跟着走：只在 presence 变化时重算的话，
 * 打开会话那一刻算出的「刚刚在线」会一直挂着——对方早已离线半小时，另一台设备上同一个人
 * 却显示「30 分钟前在线」，看起来像两边数据不一致。
 *
 * 离线且有 lastSeen 时每 30s 刷新；在线时没有相对时长，不起计时。
 */
@Composable
private fun rememberPresenceClock(presence: PresenceEntry?): Long {
    val ticking = presence != null && !presence.isOnline && (presence.lastSeen ?: 0L) > 0L
    val now by produceState(currentTimeMillis(), ticking, presence?.lastSeen) {
        value = currentTimeMillis()
        while (ticking) {
            delay(30_000)
            value = currentTimeMillis()
        }
    }
    return now
}

private fun presenceStatusText(
    presence: PresenceEntry?,
    strings: com.netonstream.privchat.ui.i18n.PrivChatStrings,
    now: Long,
): String? {
    if (presence == null) return null
    if (presence.isOnline) return strings.presenceOnline
    val lastSeen = presence.lastSeen ?: return strings.presenceOffline
    if (lastSeen <= 0L) return strings.presenceOffline
    // presence 为真源：离线时展示「N 分钟/小时/天前在线」相对时长（< 1 分钟为「刚刚在线」）。
    return Formatter.presenceLastSeen(
        lastSeen = lastSeen,
        now = now,
        justNow = strings.presenceJustNow,
        minutesAgo = strings.presenceOfflineMinutesAgo,
        hoursAgo = strings.presenceOfflineHoursAgo,
        daysAgo = strings.presenceOfflineDaysAgo,
    ) ?: strings.presenceOffline
}

/**
 * 消息行
 */
@Composable
private fun MessageRow(
    message: MessageEntry,
    isSelf: Boolean,
    showAvatar: Boolean = true,
    channelDisplayName: String = "",
    senderDisplayName: String = "",
    showSenderName: Boolean = false,
    /** 群聊发送者角色(2=群主 1=管理员);昵称旁标签「群主」橙/「管理」红。null=不显示。 */
    senderRole: Int? = null,
    /** 发送者头像 URL(群聊来自 roster hydrate;DM 来自 channel peer 头像)。 */
    senderAvatarUrl: String? = null,
    onAvatarClick: ((ULong) -> Unit)? = null,
    /** 点击消息里的 @ 提及。与 [onAvatarClick] 分开：自己发的消息不给点头像，但 @ 要能点。 */
    onMentionClick: ((ULong?, String) -> Unit)? = null,
    onPageLinkClick: ((com.netonstream.privchat.ui.models.MessagePageLink) -> Unit)? = null,
    onAvatarLongPress: ((ULong, String) -> Unit)? = null,
    peerReadPts: ULong? = null,
    reactions: List<com.netonstream.privchat.sdk.dto.ReactionChip> = emptyList(),
    selfUserId: ULong? = null,
    /** 自己的头像模型；null 时退回首字母兜底。 */
    selfAvatar: com.netonstream.privchat.ui.avatar.AvatarModel? = null,
    onRequestForward: ((MessageEntry) -> Unit)? = null,
    onReportMessage: ((MessageEntry) -> Unit)? = null,
    onVideoPreview: ((MessageEntry) -> Unit)? = null,
    onImagePreview: ((MessageEntry) -> Unit)? = null,
    onRedPacketClick: ((String) -> Unit)? = null,
    /** 撤回提示上的「重新编辑」。仅自己撤回的文本、且在时限内时非 null。 */
    onReEdit: (() -> Unit)? = null,
    onMoneyTransferClick: ((String) -> Unit)? = null,
    redPacketStatusOf: ((String) -> Int)? = null,
    onReply: ((MessageEntry) -> Unit)? = null,
    replyLookup: ((String) -> MessageEntry?)? = null,
    senderLabelOf: ((ULong) -> String)? = null,
    onReplyClick: ((ULong) -> Unit)? = null,
    isHighlighted: Boolean = false,
    onHighlightFrame: (ULong) -> Unit,
    /** 群主/管理员可在该群置顶消息（DM / 普通成员为 false）。 */
    canPin: Boolean = false,
    /** 该消息当前是否已被置顶。 */
    isPinned: Boolean = false,
    canUnpin: Boolean = canPin,
    /** 置顶/取消置顶回调（pinned=true 置顶，false 取消）。 */
    onPinMessage: ((MessageEntry, Boolean) -> Unit)? = null,
) {
    val colors = Theme.colors
    val strings = PrivChatI18n.strings
    val type = message.displayMessageType
    val scope = rememberCoroutineScope()
    var showRetryDialog by remember(message.id) { mutableStateOf(false) }
    val onFailedClick: (() -> Unit)? = if (isSelf && message.status == MessageStatus.Failed) {
        { showRetryDialog = true }
    } else {
        null
    }

    if (showRetryDialog) {
        ConfirmDialog(
            visible = true,
            title = strings.resendTitle,
            message = strings.resendConfirm,
            confirmText = strings.resendTitle,
            cancelText = strings.cancel,
            onConfirm = {
                showRetryDialog = false
                scope.launch {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.retryMessage(message.id)
                    }.onFailure { error ->
                        // 源文件已被清理时重试永远不会成功：给出「重新选择」的可执行提示，
                        // 而不是让用户反复点重发（结构化错误由 Rust Core 给出）。
                        if (error is SdkError.AttachmentSourceMissing) {
                            Toast.error(strings.messageAttachmentSourceMissing)
                        } else {
                            Toast.error(UserFacingError.message(error, strings.networkError))
                        }
                    }
                }
            },
            onCancel = { showRetryDialog = false },
        )
    }

    // 撤回 / 系统消息走整行居中布局；其余走常规气泡。
    if (message.renderType() != RenderType.BUBBLE) {
        val ctx = MessageActionPolicy.Context(
            message = message,
            isSelf = isSelf,
            nowMs = currentTimeMillis(),
        )
        if (MessageActionPolicy.isMenuAvailable(ctx)) {
            // 撤回消息：允许长按本地删除（Policy 只会返回 DeleteLocal 一项）。
            // 外层 Box 保证系统气泡始终水平居中（MessageActionsWrapper 自身有 widthIn 限制）。
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                MessageActionsWrapper(message = message, isSelf = isSelf, onRequestForward = onRequestForward, onReply = onReply, onReportMessage = onReportMessage) {
                    SystemMessageRow(message = message, onUserClick = onAvatarClick, onRedPacketClick = onRedPacketClick, onReEdit = onReEdit)
                }
            }
        } else {
            SystemMessageRow(message = message, onUserClick = onAvatarClick, onRedPacketClick = onRedPacketClick, onReEdit = onReEdit)
        }
        return
    }

    // Telegram 式侧滑引用：把消息往左拖一下就是「回复它」。
    //
    // 长按菜单里也有回复，但那是三步（长按、等菜单、选一项）；回复是聊天里最频繁的动作，
    // 值得有一个一步的手势。
    //
    // 手势用 swipeDismiss(Left)：它先等水平方向的 touch slop、并要求水平意图压过垂直漂移
    // 才接管事件，所以纵向滚动列表不会被它抢走——这也是为什么不能简单用 detectDragGestures。
    val replyDrag = remember(message.id) { Animatable(0f) }
    val replyDragScope = rememberCoroutineScope()
    // 撤回的消息没有可引用的正文；失败的消息还没有 server id，引用它没有意义。
    val canSwipeReply = onReply != null && !message.isRevoked &&
        message.status != MessageStatus.Failed
    val density = LocalDensity.current
    // 触发距离比默认的 96dp 短：这是一个轻动作，不是「划掉」。
    val replyCommitPx = with(density) { 64.dp.toPx() }
    // 手指再往左，气泡也不再跟着走：位移是反馈，不是拖拽距离的映射。
    val replyMaxTravelPx = with(density) { 72.dp.toPx() }
    val replyProgress = (replyDrag.value / replyCommitPx).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxWidth()) {
        if (canSwipeReply && replyProgress > 0f) {
            // 箭头随位移浮现，告诉用户这一下会发生什么；松手到不了阈值就跟着消失。
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.arrowBendUpLeft,
                    size = 20.dp,
                    tint = colors.mutedForeground,
                    modifier = Modifier.padding(end = 12.dp).alpha(replyProgress),
                )
            }
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(-replyDrag.value.roundToInt(), 0) }
            .then(
                if (!canSwipeReply) {
                    Modifier
                } else {
                    Modifier.swipeDismiss(
                        direction = DismissDirection.Left,
                        config = SwipeDismissConfig(commitDistanceDp = 64f),
                        // 🔴 列表回收行时手势块会连同它捕获的 message 一起被复用：
                        // 不给 key 的话，滑到的是这一条、回复的却是这一行上一次承载的
                        // 那条消息，而且那个陈旧的手势块还会吃掉本行长按菜单要等的按压。
                        key = message.id,
                        onProgress = { _, drag ->
                            replyDragScope.launch {
                                replyDrag.snapTo(drag.coerceAtMost(replyMaxTravelPx))
                            }
                        },
                        onCancel = { replyDragScope.launch { replyDrag.animateTo(0f, spring()) } },
                        onCommit = {
                            // 震一下：手指还压在屏幕上，气泡的位移不足以说明「已经触发了」。
                            HapticBridge.selectionChanged()
                            onReply?.invoke(message)
                            replyDragScope.launch { replyDrag.animateTo(0f, spring()) }
                        },
                    )
                }
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        // 对方头像
        if (!isSelf && showAvatar) {
            val peerAvatarName = senderDisplayName.ifBlank {
                channelDisplayName.ifBlank { message.fromUid.toString() }
            }
            val avatarModifier = if (onAvatarClick != null || onAvatarLongPress != null) {
                Modifier.pointerInput(message.id) {
                    detectTapGestures(
                        onTap = { onAvatarClick?.invoke(message.fromUid) },
                        onLongPress = { onAvatarLongPress?.invoke(message.fromUid, peerAvatarName) },
                    )
                }
            } else {
                Modifier
            }
            Box(modifier = avatarModifier) {
                ChatAvatar(
                    url = senderAvatarUrl,
                    name = peerAvatarName,
                    size = AvatarSizeTokens.Small.size,
                    userId = message.fromUid.toLong(),
                )
            }
            HorizontalSpacer(8.dp)
        }

        // 消息气泡（长按弹出动作菜单） + reactions
        Column(
            horizontalAlignment = if (isSelf) Alignment.End else Alignment.Start,
        ) {
            if (showSenderName && senderDisplayName.isNotBlank()) {
                Row(modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)) {
                    Text(
                        text = senderDisplayName,
                        style = Theme.typography.label,
                        color = colors.mutedForeground,
                    )
                    // 三端统一:群主橙字、管理红字(web/h5 同色)。
                    when (senderRole) {
                        1 -> Text(
                            text = "【${strings.groupOwner}】",
                            style = Theme.typography.label,
                            color = Color(0xFFF97316),
                            modifier = Modifier.padding(start = 2.dp),
                        )
                        2 -> Text(
                            text = "【${strings.groupAdminTag}】",
                            style = Theme.typography.label,
                            color = Color(0xFFEF4444),
                            modifier = Modifier.padding(start = 2.dp),
                        )
                    }
                }
            }
            // REPLY_SPEC §4.3：命中高亮时在气泡之上叠加一层主题色蒙版，800ms 后淡出。
            val flashAlpha by animateFloatAsState(
                targetValue = if (isHighlighted) 0.25f else 0f,
                animationSpec = tween(durationMillis = 220),
            )
            val bubbleShape = RoundedCornerShape(
                topStart = if (isSelf) 16.dp else 4.dp,
                topEnd = 16.dp,
                bottomStart = 16.dp,
                bottomEnd = if (isSelf) 4.dp else 16.dp,
            )
            // 图片/视频是「全幅媒体」气泡：内容本身带圆角铺满，不应再套 self/other 气泡底色，
            // 否则深色主题下 outgoing 黑底会在图片四周露出黑边。媒体气泡背景透明。
            //
            // 语音也走这条：它要的是**一个只属于语音的气泡**。挂在公共气泡里的话，时间、
            // 发送状态、上传进度和语音条共处一格——用户点气泡里那些地方不会播放，只有压中
            // 喇叭那一小块才行，看着就像点不动。自带气泡之后整块都可点，footer 落在气泡外。
            val isMediaBubble = type == MessageType.IMAGE ||
                type == MessageType.VIDEO ||
                type == MessageType.VOICE
            // 资金卡片（红包/转账）是独立卡片，自带底色/圆角，不套黑色文本气泡。
            val isMoneyCard = type == MessageType.RED_PACKET || type == MessageType.MONEY_TRANSFER
            val bubbleBackground = when {
                isMediaBubble || isMoneyCard -> Color.Transparent
                isSelf -> colors.messageBubbleSelf
                else -> colors.messageBubbleOther
            }
            // 发送状态摆在气泡**外面**，贴着气泡底边。气泡里只剩内容，宽度回到由内容
            // 决定；状态在左侧（自己发的消息靠右，状态自然落在气泡和屏幕中间那侧）。
            Row(verticalAlignment = Alignment.Bottom) {
            if (isSelf && !isMoneyCard) {
                MessageSendStatus(
                    message = message,
                    peerReadPts = peerReadPts,
                    color = colors.mutedForeground,
                    onFailedClick = onFailedClick,
                )
                HorizontalSpacer(4.dp)
            }
            MessageActionsWrapper(
                message = message,
                isSelf = isSelf,
                onRequestForward = onRequestForward,
                onReply = onReply,
                onReportMessage = onReportMessage,
                canPin = canPin,
                isPinned = isPinned,
                canUnpin = canUnpin,
                onPinMessage = onPinMessage,
            ) {
                Box(
                    // 媒体气泡（透明底 + 0 padding）不能套外层圆角 clip：图片本身在 ImageContent 内
                    // 已有圆角，外层 clip 会把贴边的 footer（时间/状态）右下角切掉。文字气泡保留圆角。
                    modifier = Modifier
                        .then(if (isMediaBubble || isMoneyCard) Modifier else Modifier.clip(bubbleShape))
                        .background(bubbleBackground),
                ) {
                    Column {
                        message.replyToServerMessageId?.let { replyId ->
                            val original = replyLookup?.invoke(replyId)
                            ReplyQuoteBanner(
                                original = original,
                                isSelf = isSelf,
                                senderLabelOf = senderLabelOf,
                                onClick = if (onReplyClick != null) {
                                    { replyId.toULongOrNull()?.let(onReplyClick) }
                                } else null,
                            )
                        }
                        MessageContent(
                            message = message,
                            isSelf = isSelf,
                            peerReadPts = peerReadPts,
                            onFailedClick = onFailedClick,
                            onVideoPreview = onVideoPreview,
                            onImagePreview = onImagePreview,
                            onContactClick = onAvatarClick,
                            onMentionClick = onMentionClick,
                            onPageLinkClick = onPageLinkClick,
                            onRedPacketClick = onRedPacketClick,
                            onMoneyTransferClick = onMoneyTransferClick,
                            channelDisplayName = channelDisplayName,
                            redPacketStatusOf = redPacketStatusOf,
                        )
                    }
                    if (isHighlighted && flashAlpha > 0f) {
                        LaunchedEffect(message.id) {
                            androidx.compose.runtime.withFrameNanos { }
                            onHighlightFrame(message.id)
                        }
                    }
                    if (flashAlpha > 0f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(bubbleShape)
                                .alpha(flashAlpha)
                                .background(colors.primary),
                        )
                    }
                }
            }
            }
            if (reactions.isNotEmpty()) {
                VerticalSpacer(4.dp)
                MessageReactionsRow(
                    message = message,
                    reactions = reactions,
                    selfUserId = selfUserId,
                )
            }
        }

        // 自己头像（可选）
        if (isSelf && showAvatar) {
            HorizontalSpacer(8.dp)
            // 自己的头像走全局 AvatarModel（AvatarStore，与「我」页/好友/群成员同一套解析）。
            //
            // 这里原来写死 `url = null` + `name = strings.messageSenderSelf`：url 恒空，
            // 所以上传过的头像永远不显示；name 是「我」这个字，所以首字母兜底画出来的也是
            // 「我」而不是昵称首字。一个昵称叫 Demo 的用户，气泡边上却是「我」——
            // 它压根没走全局头像那条路。
            if (selfAvatar != null) {
                com.netonstream.privchat.ui.avatar.PrivChatAvatar(
                    model = selfAvatar,
                    size = AvatarSizeTokens.Small.size,
                    modifier = Modifier.align(Alignment.Bottom),
                )
            } else {
                ChatAvatar(
                    url = null,
                    name = strings.messageSenderSelf,
                    size = AvatarSizeTokens.Small.size,
                    userId = selfUserId?.toLong(),
                    modifier = Modifier.align(Alignment.Bottom),
                )
            }
        }
    }
    }
}

/**
 * 系统消息行（spec/05-feature/SYSTEM_MESSAGE_SPEC）。
 *
 * 文案优先级：
 * 1. 撤回状态 → `strings.messageRevoked` 本地化兜底
 * 2. 协议 `template + refs` → 走 [SystemTemplateText]（AnnotatedString，user 类型可点击）
 * 3. 都没有 → 渲染 `parsed.text` 原文（向后兼容老的纯文本系统消息）
 */
@Composable
private fun SystemMessageRow(
    message: MessageEntry,
    onUserClick: ((ULong) -> Unit)? = null,
    onRedPacketClick: ((String) -> Unit)? = null,
    /** 自己刚撤回的文本消息：点「重新编辑」把原文放回输入框。null=不显示。 */
    onReEdit: (() -> Unit)? = null,
) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    val parsed = message.parsedContent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(colors.muted)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            // 系统消息是独立表面：正文与链接都从它自己的底色解析，不继承品牌气泡。
            //
            // 正文原来用全局 mutedForeground：浅色下 #8A8A8E 对 #F4F4F5 只有 3.13，
            // 达不到普通正文的 4.5——而系统消息是要读的内容。弱化交给字号/居中/底纹，
            // 不靠把字调灰。全局 mutedForeground 本身不动。
            val sys = colors.systemMessageStyle
            when {
                message.isRevoked -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = strings.messageRevoked,
                        style = Theme.typography.label,
                        color = sys.text,
                    )
                    if (onReEdit != null) {
                        HorizontalSpacer(6.dp)
                        LinkButton(
                            text = strings.messageRevokedReEdit,
                            onClick = onReEdit,
                            size = LinkSize.SMALL,
                            color = sys.link,
                        )
                    }
                }
                parsed.callHistory != null -> Text(
                    text = strings.dCall.historySummary(parsed.callHistory),
                    style = Theme.typography.label,
                    color = sys.text,
                )
                parsed.systemTemplate != null -> SystemTemplateText(
                    template = parsed.systemTemplate,
                    refs = parsed.systemRefs ?: emptyList(),
                    templateDict = strings.systemTemplates,
                    listSeparator = strings.systemListSeparator,
                    textColor = sys.text,
                    linkColor = sys.link,
                    onUserClick = onUserClick,
                    onRedPacketClick = onRedPacketClick,
                )
                else -> Text(
                    text = parsed.text ?: "",
                    style = Theme.typography.label,
                    color = sys.text,
                )
            }
        }
    }
}

/**
 * 系统消息模板渲染（spec/05-feature/SYSTEM_MESSAGE_SPEC §4.1）。
 *
 * 占位符两种：
 * - `{i}`  → 替换为 `refs[i].text`
 * - `{n+}` → 列表展开：消费 `refs[n..]`，元素之间用 [listSeparator] 拼接（处理"X 邀请 A、B、C 加入了群聊"这种不定数量）
 *
 * `type == "user"` 的 ref 渲染为可点击 [LinkAnnotation.Clickable]，点击调 [onUserClick]
 * （target_id 是 ULong 字符串）；其它类型作纯文本渲染。
 *
 * i18n key 判定（spec §4.1）：含点号且全为 `[a-z0-9._]` 视为 key，否则字面量。
 * 异常路径（key 未命中、占位越界、target_id 非数字）一律降级为字面文本，不抛错。
 */
@Composable
private fun SystemTemplateText(
    template: String,
    refs: List<com.netonstream.privchat.ui.models.MessageRef>,
    templateDict: Map<String, String>,
    listSeparator: String,
    textColor: Color,
    linkColor: Color,
    onUserClick: ((ULong) -> Unit)?,
    onRedPacketClick: ((String) -> Unit)? = null,
) {
    val isI18nKey = template.contains('.') &&
        template.all { it.isLowerCase() || it.isDigit() || it == '.' || it == '_' }
    val effective = if (isI18nKey) templateDict[template] ?: template else template

    val linkStyle = TextLinkStyles(style = SpanStyle(color = linkColor))

    val annotated = buildAnnotatedString {
        // 占位符正则：`{i}` 或 `{i+}`
        val regex = Regex("\\{(\\d+)(\\+)?\\}")
        var cursor = 0
        regex.findAll(effective).forEach { match ->
            // append literal slice before placeholder
            if (match.range.first > cursor) {
                append(effective.substring(cursor, match.range.first))
            }
            val startIdx = match.groupValues[1].toIntOrNull() ?: -1
            val isList = match.groupValues[2] == "+"

            if (startIdx < 0) {
                append(match.value)
            } else if (isList) {
                // {n+}: refs[n..] joined with listSeparator
                val tail = if (startIdx < refs.size) refs.subList(startIdx, refs.size) else emptyList()
                tail.forEachIndexed { i, ref ->
                    if (i > 0) append(listSeparator)
                    appendRefSpan(ref, linkStyle, onUserClick, onRedPacketClick)
                }
            } else {
                // {i}: single ref
                val ref = refs.getOrNull(startIdx)
                if (ref == null) {
                    append(match.value) // 越界：保留占位符字面，不抛错
                } else {
                    appendRefSpan(ref, linkStyle, onUserClick, onRedPacketClick)
                }
            }
            cursor = match.range.last + 1
        }
        if (cursor < effective.length) {
            append(effective.substring(cursor))
        }
    }

    StyledText(
        text = annotated,
        color = textColor,
        style = Theme.typography.label,
    )
}

/**
 * 把一个 [com.netonstream.privchat.ui.models.MessageRef] 渲染为 AnnotatedString 片段。
 *
 * `user` 类型加 [LinkAnnotation.Clickable] 包裹（点击触发 [onUserClick]）；
 * `red_packet` 类型点击触发 [onRedPacketClick]（target_id = redPacketId，跳红包详情，RP-7-B2）；其他类型纯文本。
 * Spec §4 + MESSAGE_REF_SPEC §3：未知类型降级为纯文本。
 */
private fun com.tencent.kuikly.compose.ui.text.AnnotatedString.Builder.appendRefSpan(
    ref: com.netonstream.privchat.ui.models.MessageRef,
    linkStyle: TextLinkStyles,
    onUserClick: ((ULong) -> Unit)?,
    onRedPacketClick: ((String) -> Unit)? = null,
) {
    when (ref.type) {
        "user" -> {
            val targetUid = ref.targetId.toULongOrNull()
            if (targetUid != null && onUserClick != null) {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "user-${ref.targetId}",
                        styles = linkStyle,
                        linkInteractionListener = LinkInteractionListener { onUserClick(targetUid) },
                    ),
                ) {
                    append(ref.text)
                }
            } else {
                append(ref.text)
            }
        }
        "red_packet" -> {
            if (ref.targetId.isNotBlank() && onRedPacketClick != null) {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "red_packet-${ref.targetId}",
                        styles = linkStyle,
                        linkInteractionListener = LinkInteractionListener { onRedPacketClick(ref.targetId) },
                    ),
                ) {
                    append(ref.text)
                }
            } else {
                append(ref.text)
            }
        }
        else -> append(ref.text)
    }
}

/**
 * 气泡下方的 reaction chips 行：按 emoji 聚合为胶囊芯片，
 * 显示表情+数量；点击切换自己的反应（已反应则取消，未反应则添加）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MessageReactionsRow(
    message: MessageEntry,
    reactions: List<com.netonstream.privchat.sdk.dto.ReactionChip>,
    selfUserId: ULong?,
) {
    val colors = Theme.colors
    val strings = PrivChatI18n.strings
    val scope = rememberCoroutineScope()

    suspend fun refreshReactions() {
        val updated = withContext(Dispatchers.Default) {
            PrivChat.client.reactions(message.channelId, message.id)
        }
        updated.onSuccess { PrivChat.setMessageReactions(message.id, it) }
    }

    FlowRow(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .widthIn(max = 260.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        reactions.forEach { chip ->
            val selfReacted = selfUserId != null && chip.userIds.contains(selfUserId)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.muted)
                    .clickable {
                        scope.launch {
                            val result = withContext(Dispatchers.Default) {
                                if (selfReacted) {
                                    PrivChat.client.removeReaction(message.id, chip.emoji)
                                } else {
                                    PrivChat.client.addReaction(message.id, chip.emoji)
                                }
                            }
                            result.onSuccess { refreshReactions() }
                                .onFailure { error ->
                                    Toast.error(UserFacingError.message(error, strings.networkError))
                                }
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = chip.emoji,
                    modifier = Modifier.appleEmoji(),
                    style = Theme.typography.bodySmall,
                    color = colors.foreground,
                )
                Text(
                    text = chip.count.toString(),
                    style = Theme.typography.label,
                    color = colors.mutedForeground,
                )
            }
        }
    }
}

/**
 * 输入状态指示器
 *
 * 显示"对方正在输入..."提示，自动过滤已过期的 typing 事件
 */
@Composable
private fun TypingBubble(channelId: ULong, peerName: String) {
    val typingMap by PrivChat.typingUserIds.collectAsState()
    var tick by remember { mutableStateOf(0L) }
    LaunchedEffect(typingMap) {
        if (typingMap[channelId]?.isNotEmpty() == true) {
            delay(5_000)
            tick++
        }
    }
    val activeUsers = remember(typingMap, tick) { PrivChat.activeTypingUsers(channelId) }

    if (activeUsers.isEmpty()) {
        VerticalSpacer(4.dp)
        return
    }

    val colors = Theme.colors

    val infiniteTransition = rememberInfiniteTransition()
    val dot1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse)
    )
    val dot2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 150), RepeatMode.Reverse)
    )
    val dot3 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, delayMillis = 300), RepeatMode.Reverse)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 64.dp, top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        ChatAvatar(
            url = null,
            name = peerName.ifBlank { "?" },
            size = AvatarSizeTokens.Small.size,
            userId = activeUsers.firstOrNull()?.toLong(),
        )
        HorizontalSpacer(8.dp)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(colors.messageBubbleOther)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(dot1, dot2, dot3).forEach { anim ->
                    val offsetY = (-6f * sin(anim * PI.toFloat())).dp
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .offset(y = offsetY)
                            .clip(RoundedCornerShape(50))
                            .background(colors.messageTextOther.copy(alpha = 0.5f + 0.5f * anim))
                    )
                }
            }
        }
    }
}

/**
 * 消息分组分隔线（UX-11 时间合并 + UX-5 跨日日期分隔线）。
 *
 * 规则：
 * - 首条消息或跨自然日 → "今天 HH:mm" / "昨天 HH:mm" / "M月d日 HH:mm" / "yyyy年M月d日 HH:mm"
 * - 同日 + 与上一条间隔 > 5 分钟 → "HH:mm"
 * - 同日 + 间隔 ≤ 5 分钟 → 不渲染
 */
@Composable
private fun MessageGroupDivider(previous: MessageEntry?, current: MessageEntry) {
    val prevTs = previous?.timestamp?.toLong() ?: 0L
    val currTs = current.timestamp.toLong()
    val crossDay = previous == null || !Formatter.isSameLocalDay(prevTs, currTs)
    val label = when {
        crossDay -> Formatter.messageSeparatorTime(currTs)
        (currTs - prevTs) > 5 * 60_000L -> Formatter.messageTime(currTs)
        else -> null
    } ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = Theme.typography.caption,
            color = Theme.colors.mutedForeground,
        )
    }
}

/**
 * 浮动日期胶囊（UX-5）。
 *
 * 显示于消息列表顶部，跟随首条可见消息的日期更新；停止滚动 1.5 秒后淡出。
 */
@Composable
private fun FloatingDateHeader(label: String) {
    val colors = Theme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.mutedForeground.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = Theme.typography.caption,
            color = Color.White,
        )
    }
}

/**
 * 未读消息分隔线（UX-7）。
 * 居中灰色横条 + 文字：`── 以下为未读消息 (N) ──`。
 */
@Composable
private fun UnreadDivider(count: Int) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .background(colors.mutedForeground.copy(alpha = 0.35f))
                .padding(vertical = 0.5.dp),
        )
        HorizontalSpacer(8.dp)
        Text(
            text = strings.unreadDividerLabel.withArgs(count),
            style = Theme.typography.caption,
            color = colors.mutedForeground,
        )
        HorizontalSpacer(8.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .background(colors.mutedForeground.copy(alpha = 0.35f))
                .padding(vertical = 0.5.dp),
        )
    }
}

/**
 * 新消息浮动气泡（UX-8）。
 * 用户在历史区滚动时显示，点击回到底部并清空计数。
 */
@Composable
private fun NewMessagesBubble(count: Int, onClick: () -> Unit) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(1.dp, colors.mutedForeground.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.unreadJumpLabel.withArgs(count),
            style = Theme.typography.label,
            color = colors.primary,
        )
        HorizontalSpacer(6.dp)
        Icon(Icons.caretDown,
            tint = colors.primary,
            size = IconSizes.Default.lg,
        )
    }
}

/**
 * 消息输入栏
 */
@Composable
private fun MessageInputBar(
    channelId: ULong,
    recovered: ChatEdit?,
    text: String,
    onTextChange: (String) -> Unit,
    panelMode: InputPanelMode,
    onPanelModeChange: (InputPanelMode) -> Unit,
    initialVoiceMode: Boolean = false,
    onVoiceModeChange: (Boolean) -> Unit = {},
    voiceRecordingState: VoiceRecordingState = VoiceRecordingState.IDLE,
    onVoiceRecordStart: () -> Unit = {},
    onVoiceRecordZoneChange: (inCancelZone: Boolean) -> Unit = {},
    onVoiceRecordEnd: () -> Unit = {},
    onVoiceRecordCancel: () -> Unit = {},
    systemSafeAreaBottom: Dp = 0.dp,
    keyboardHeight: Dp = 0.dp,
    loading: Boolean = false,
    onPickImage: () -> Unit = {},
    onPickCamera: () -> Unit = {},
    onPickFile: () -> Unit = {},
    onLocation: () -> Unit = {},
    onCall: (() -> Unit)? = null,
    onSticker: suspend (com.netonstream.privchat.sdk.dto.StickerMessagePayload) -> Result<ULong>,
    onRedPacket: () -> Unit = {},
    onMoneyTransfer: () -> Unit = {},
    moneyEnabled: Boolean = false,
    onContact: () -> Unit = {},
    onSend: () -> Unit,
    replyPending: Boolean = false,
    /**
     * 计数器：每加一次，把焦点要回输入框并唤起键盘。
     *
     * 用计数器而不是 Boolean：连续两次「选完人回到输入框」之间没有 false 可归零，
     * 用 Boolean 的话第二次不会触发。
     */
    focusRequestNonce: Int = 0,
    // BOT_INTERACTION_SPEC §3.1：bot/system/official 会话在输入栏最前面显示菜单按钮。
    showMenuButton: Boolean = false,
    onMenuClick: () -> Unit = {},
) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var voiceMode by remember { mutableStateOf(initialVoiceMode) }
    var pendingPanelMode by remember { mutableStateOf<InputPanelMode?>(null) }
    var displayedPanelMode by remember { mutableStateOf(InputPanelMode.NONE) }
    var reservePanelHost by remember { mutableStateOf(false) }
    var overlayReservedPanelHost by remember { mutableStateOf(false) }
    var inputFocused by remember { mutableStateOf(false) }
    var stickerSearchActive by remember { mutableStateOf(false) }
    val inputFocusRequester = remember { FocusRequester() }
    var pendingAutoFocus by remember { mutableStateOf(false) }
    // REPLY_SPEC §4.3：进入回复态后自动聚焦文本输入并弹键盘；语音模式不触发，避免打断录音体验。
    LaunchedEffect(replyPending) {
        if (replyPending && !voiceMode) {
            pendingAutoFocus = true
        }
    }
    // 🔴 @ 面板选完人之后要把键盘还回来。
    //
    // 面板弹出时收了键盘（不收的话面板只剩一条缝），选完人如果不还，用户面对的是
    // 一个刚插进 `@张三 ` 的输入框和一个没有键盘的屏幕，还得再点一次输入框才能接着打字。
    LaunchedEffect(focusRequestNonce) {
        if (focusRequestNonce > 0 && !voiceMode) {
            pendingAutoFocus = true
        }
    }
    var lastKeyboardHeight by remember { mutableStateOf(0f) }
    // strings 进 key：切语言后这些标签必须重算，否则加号面板还停在旧语言。
    val plusActions = run {
        buildList {
            add(PlusAction(Icons.image, strings.plusAlbum, onPickImage))
            add(PlusAction(Icons.camera, strings.plusCamera, onPickCamera))
            onCall?.let { call -> add(PlusAction(Icons.phone, strings.dCall.entry, call)) }
            if (com.netonstream.privchat.ui.platform.LocationUiBridge.available) {
                add(PlusAction(Icons.flag, strings.plusLocation, onLocation))
            }
            // 红包/转账 PLATFORM-only：moneyEnabled 才显示（BUILTIN 隐藏入口）。
            if (moneyEnabled) {
                add(PlusAction(Icons.envelopeSimple, strings.plusRedPacket, onRedPacket))
                add(PlusAction(Icons.envelopeSimple, strings.plusMoneyTransfer, onMoneyTransfer))
            }
            add(PlusAction(Icons.paperclip, strings.plusFile, onPickFile))
            add(PlusAction(Icons.addressBook, strings.plusContact, onContact))
        }
    }
    val plusPages = remember(plusActions) { plusActions.chunked(8) }
    val emojiEditor = rememberAppleEmojiEditorController(text, onTextChange)
    val editorMemory = LocalChatEditorMemory.current
    val windowActive = LocalChatWindowActive.current
    var restoreFocus by remember { mutableStateOf(recovered?.focused == true) }
    var resumePending by remember(channelId, emojiEditor) { mutableStateOf(false) }
    // ArkUI resets the range when the native TextArea acquires focus. Publish it once
    // after that transition, never over a new edit or an active IME composition.
    val ohosEditor = com.tencent.kuikly.compose.ui.platform.LocalConfiguration.current.platform == "ohos"
    val deferRange = ohosEditor &&
        recovered?.focused == true && recovered.start != recovered.end
    val activeWindow by rememberUpdatedState(windowActive)
    val imeShown by rememberUpdatedState(keyboardHeight > 0.dp)
    LaunchedEffect(emojiEditor, channelId) {
        val edit = recovered ?: return@LaunchedEffect
        if (deferRange) {
            val state = emojiEditor.state
            fun changed() = state.text.toString() != edit.text || state.composition != null ||
                editorMemory?.composing(channelId) == true
            // Focus may precede keyboard attachment. A physical keyboard may never produce insets.
            val focused = kotlinx.coroutines.withTimeoutOrNull(1500) {
                snapshotFlow { inputFocused || !activeWindow || changed() }.first { it }
            } ?: false
            if (!focused || !inputFocused || !activeWindow || changed()) return@LaunchedEffect
            kotlinx.coroutines.withTimeoutOrNull(350) {
                snapshotFlow { imeShown || !activeWindow || !inputFocused || changed() }.first { it }
            }
            androidx.compose.runtime.withFrameNanos { }
            if (!activeWindow || !inputFocused || changed() || !state.selection.collapsed ||
                state.selection.end != state.text.length) return@LaunchedEffect
        }
        emojiEditor.state.edit {
            selection = com.tencent.kuikly.compose.ui.text.TextRange(
                edit.start.coerceIn(0, length), edit.end.coerceIn(0, length)
            )
        }
    }
    LaunchedEffect(windowActive, restoreFocus) {
        if (windowActive && restoreFocus) {
            restoreFocus = false
            pendingAutoFocus = true
        }
    }
    val nativeComposition = editorMemory?.nativeComposition?.collectAsState()
    LaunchedEffect(emojiEditor, editorMemory, channelId) {
        if (editorMemory != null) snapshotFlow {
            val state = emojiEditor.state
            if (nativeComposition?.value == true || state.composition != null) null else ChatEdit(
                state.text.toString(), state.selection.start, state.selection.end, inputFocused || restoreFocus || resumePending
            )
        }.collect { editorMemory.publish(channelId, it) }
    }
    // 输入栏的两级高度：中间的单行输入框 / 「按住 说话」比两侧按钮高一档，两侧的圆形
    // 按钮与发送按钮是 gearui `ButtonSize.SMALL` 的 36dp。一样高时中间那条撑不起来，
    // 整条栏子看着又扁又挤。
    //
    // 行是底部对齐的（多行输入时输入框向上长、按钮留在底部），所以两侧控件垫上
    // [inputButtonInset] 的底边距：单行时圆心与输入框中线水平对齐，多行时对齐最后一行。
    val inputControlHeight = 42.dp
    val inputButtonSize = 36.dp
    val inputButtonInset = (inputControlHeight - inputButtonSize) / 2
    val panelHostHeight = 228.dp
    val panelTopSpacing = 8.dp
    val rawKeyboardVisible = keyboardHeight > 0.dp
    // 对键盘消失信号做 150ms 防抖，避免切换 app 时系统短暂重置 inset 导致布局闪烁
    var keyboardVisible by remember { mutableStateOf(rawKeyboardVisible) }

    // 语音→文字：只把焦点请求交给 textarea 的 autoFocus 不足以在 iOS 上唤起键盘，
    // 必须显式 show()；delay 一帧等 textarea 完成组合，否则 requestFocus 落空。
    // 也跟着 focusRequestNonce 重跑：pendingAutoFocus 只在文本框真的拿到焦点时才归零，
    // 上一次没落地就还是 true——再置一次 true 不是变化，这个 effect 就不会重跑，
    // 于是"第二次请求焦点"悄悄丢掉了。
    LaunchedEffect(voiceMode, pendingAutoFocus, focusRequestNonce, stickerSearchActive, ohosEditor && windowActive) {
        if ((!ohosEditor || windowActive) && !voiceMode && pendingAutoFocus && !stickerSearchActive) {
            // 等 textarea 完成组合并挂上原生输入视图，再请求焦点。焦点先到位、
            // 随后 show() 才能把软键盘唤起（先 show 后 focus 会被忽略）。
            delay(80)
            runCatching { inputFocusRequester.requestFocus() }
            keyboardController?.show()
            delay(120)
            if (!keyboardVisible) {
                runCatching { inputFocusRequester.requestFocus() }
                keyboardController?.show()
            }
        }
    }
    LaunchedEffect(rawKeyboardVisible) {
        if (rawKeyboardVisible) {
            keyboardVisible = true
        } else {
            delay(150)
            keyboardVisible = false
        }
    }
    val hostVisible = displayedPanelMode != InputPanelMode.NONE || pendingPanelMode != null || reservePanelHost
    // ArkUI detaches RichEditor on window blur while Compose may still report focus.
    // Re-arm only an editor that owned focus before the switch.
    val resumeEditor = remember(channelId, emojiEditor) { EditorReactivation() }
    val blocked = voiceMode || hostVisible || stickerSearchActive || com.gearui.overlay.isEditorBlockedByModal()
    LaunchedEffect(windowActive, blocked, resumeEditor) {
        if (!ohosEditor) return@LaunchedEffect
        val state = emojiEditor.state
        val composing = state.composition != null || editorMemory?.composing(channelId) == true
        val owned = inputFocused || resumePending
        if (blocked || composing) resumePending = false
        val resume = resumeEditor.transition(windowActive, owned, blocked || composing)
        if (!windowActive && owned && !blocked && !composing) {
            // Retain intent for persistence and a second switch during the next request.
            resumePending = true
            if (inputFocused) focusManager.clearFocus(force = true)
        }
        if (!resume) return@LaunchedEffect
        val before = state.text.toString()
        val range = state.selection
        fun unchanged() = activeWindow && state.text.toString() == before &&
            state.composition == null && editorMemory?.composing(channelId) != true
        androidx.compose.runtime.withFrameNanos { }
        if (!unchanged() || state.selection != range) {
            resumePending = false
            return@LaunchedEffect
        }
        if (inputFocused) {
            resumePending = false
            return@LaunchedEffect
        }
        inputFocusRequester.requestFocus()
        kotlinx.coroutines.withTimeoutOrNull(500) { snapshotFlow { inputFocused }.first { it } }
        resumePending = false
        if (!inputFocused || !unchanged()) return@LaunchedEffect
        keyboardController?.show()
        delay(150)
        if (inputFocused && unchanged() && state.selection.collapsed && state.selection.end == before.length &&
            range != state.selection) state.edit { selection = range }
    }
    // 过渡期间用键盘高度撑起面板区域，使输入框位置保持不动；panel 显示时 bottom padding 切换为 collapsed inset
    val effectivePanelHeight = ((lastKeyboardHeight - panelTopSpacing.value).coerceAtLeast(panelHostHeight.value)).dp
    val obstacle = LocalComposerAvoidance.current
    val density = LocalDensity.current
    var editorHeight by remember { mutableStateOf(inputControlHeight) }
    val watching = obstacle != null && inputFocused && windowActive && !voiceMode &&
        !hostVisible && !stickerSearchActive && keyboardHeight <= 0.dp &&
        !com.gearui.overlay.isEditorBlockedByModal()
    var placement by remember(channelId, watching, obstacle) { mutableStateOf(ComposerPlacement()) }
    val localLift = placement.padding.dp
    val heightCap = placement.maxEditorHeight
    LaunchedEffect(channelId, watching, obstacle, editorHeight, systemSafeAreaBottom) {
        if (!watching || obstacle == null) return@LaunchedEffect
        val cadence = ComposerCadence()
        while (true) {
            // Always measure the original row, never the already lifted editor.
            val next = obstacle.placement(editorHeight.value + 16f, systemSafeAreaBottom.value)
            placement = if (next.padding.isFinite() && next.padding > 0f) next else ComposerPlacement()
            kotlinx.coroutines.delay(cadence.delayMillis(placement))
        }
    }
    val effectiveBottomPadding = if (hostVisible && !stickerSearchActive) {
        systemSafeAreaBottom
    } else {
        maxOf(systemSafeAreaBottom, keyboardHeight)
    }

    fun closeAllPanels() {
        logMessageInputBar(
            "closeAllPanels panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost systemBottom=${systemSafeAreaBottom.value} keyboard=${keyboardHeight.value}"
        )
        pendingPanelMode = null
        stickerSearchActive = false
        reservePanelHost = false
        overlayReservedPanelHost = false
        displayedPanelMode = InputPanelMode.NONE
        onPanelModeChange(InputPanelMode.NONE)
    }

    fun requestPanel(targetMode: InputPanelMode) {
        logMessageInputBar(
            "requestPanel target=$targetMode panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost focused=$inputFocused systemBottom=${systemSafeAreaBottom.value} keyboard=${keyboardHeight.value}"
        )
        if (!keyboardVisible) {
            // 无键盘：直接切换面板，不需要 overlay 过渡
            pendingPanelMode = null
            reservePanelHost = false
            overlayReservedPanelHost = false
            displayedPanelMode = targetMode
            onPanelModeChange(targetMode)
            return
        }
        reservePanelHost = true
        overlayReservedPanelHost = true
        pendingPanelMode = targetMode
        displayedPanelMode = InputPanelMode.NONE
        onPanelModeChange(InputPanelMode.NONE)
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    fun transitionPanelToKeyboard() {
        logMessageInputBar(
            "transitionPanelToKeyboard panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost focused=$inputFocused systemBottom=${systemSafeAreaBottom.value} keyboard=${keyboardHeight.value}"
        )
        reservePanelHost = true
        overlayReservedPanelHost = true
        pendingPanelMode = null
        displayedPanelMode = InputPanelMode.NONE
        onPanelModeChange(InputPanelMode.NONE)
    }

    LaunchedEffect(panelMode) {
        // 仅当面板实际显示时才响应外部关闭，避免干扰表情→键盘的过渡流程
        if (panelMode == InputPanelMode.NONE && displayedPanelMode != InputPanelMode.NONE) {
            closeAllPanels()
        }
    }

    LaunchedEffect(keyboardHeight) {
        logMessageInputBar(
            "systemBottom=${systemSafeAreaBottom.value} keyboardHeight=${keyboardHeight.value} keyboardVisible=$keyboardVisible panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost focused=$inputFocused"
        )
        if (keyboardHeight.value > lastKeyboardHeight) {
            lastKeyboardHeight = keyboardHeight.value
        }
    }

    LaunchedEffect(pendingPanelMode, keyboardVisible) {
        val targetMode = pendingPanelMode ?: return@LaunchedEffect
        if (!keyboardVisible) {
            logMessageInputBar(
                "pendingResolved target=$targetMode keyboardVisible=$keyboardVisible keyboard=${keyboardHeight.value}"
            )
            displayedPanelMode = targetMode
            reservePanelHost = false
            overlayReservedPanelHost = false
            pendingPanelMode = null
            onPanelModeChange(targetMode)
        }
    }

    LaunchedEffect(inputFocused, keyboardVisible, reservePanelHost, displayedPanelMode, pendingPanelMode) {
        if (pendingPanelMode != null) return@LaunchedEffect
        if (displayedPanelMode != InputPanelMode.NONE) return@LaunchedEffect
        if (!reservePanelHost) return@LaunchedEffect
        if (inputFocused && keyboardVisible) {
            logMessageInputBar(
                "releaseReserveForKeyboard focused=$inputFocused keyboardVisible=$keyboardVisible keyboard=${keyboardHeight.value}"
            )
            reservePanelHost = false
            overlayReservedPanelHost = false
        }
    }


    LaunchedEffect(panelMode, displayedPanelMode, pendingPanelMode, reservePanelHost, overlayReservedPanelHost, inputFocused, keyboardVisible, hostVisible) {
        logMessageInputBar(
            "state panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost hostVisible=$hostVisible focused=$inputFocused keyboardVisible=$keyboardVisible systemBottom=${systemSafeAreaBottom.value} keyboard=${keyboardHeight.value}"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // A detached panel is not a window inset. Move just this row over the
            // list, without consuming its viewport or displacing the scroll anchor.
            .then(
                if (localLift > effectiveBottomPadding) {
                    Modifier.offset(y = effectiveBottomPadding - localLift)
                } else Modifier
            )
            // 整条输入栏都算"输入区域"，不只是那个文本框。
            // 发送/表情/加号在框外面，但它们属于输入这件事——发一条就把键盘收掉不是
            // 用户要的。规则是「点在输入区域内不收键盘」，区域由这里划定。
            .keyboardDismissExempt()
            .background(colors.surface),
    ) {
        // 顶部分隔线（与 BottomNavBar 一致）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.border),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
            // 最左：bot/system/official 会话的菜单按钮（BOT_INTERACTION_SPEC §3.1）
            if (showMenuButton) {
                CircleIconButton(
                    modifier = Modifier.padding(bottom = inputButtonInset),
                    icon = Icons.list,
                    onClick = {
                        closeAllPanels()
                        onMenuClick()
                    }
                )
                HorizontalSpacer(8.dp)
            }

            // 左侧：语音/键盘切换
                CircleIconButton(
                    modifier = Modifier.padding(bottom = inputButtonInset),
                    // 语音模式下这个按钮是"回到打字"，图标就该是键盘。之前用的是聊天气泡
                    // （chat_circle），它表达的是"会话"，看着像另开一个聊天。
                    icon = if (voiceMode) Icons.keyboard else Icons.microphone,
                    onClick = {
                        val enteringVoice = !voiceMode
                        voiceMode = enteringVoice
                        onVoiceModeChange(enteringVoice)
                        closeAllPanels()
                        if (enteringVoice) {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        } else {
                            pendingAutoFocus = true
                        }
                    }
                )

                HorizontalSpacer(8.dp)

                if (voiceMode) {
                    val isInCancelZone = voiceRecordingState == VoiceRecordingState.CANCEL_ZONE
                    val isRecording = voiceRecordingState != VoiceRecordingState.IDLE
                    val btnBackground = when {
                        isInCancelZone -> Color(0xFFE53935)
                        isRecording -> colors.primary
                        else -> colors.muted
                    }
                    val btnText = when {
                        isInCancelZone -> strings.voiceReleaseToCancel
                        isRecording -> strings.voiceReleaseToSend
                        else -> strings.voiceHoldToTalk
                    }
                    val btnTextColor = if (isInCancelZone) Color.White
                                      else if (isRecording) colors.primaryForeground
                                      else colors.foreground
                    // 取消阈值：手指上滑 60dp
                    val cancelThresholdPx = with(LocalDensity.current) { 60.dp.toPx() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(inputControlHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .background(btnBackground)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    onVoiceRecordStart()
                                    var inCancel = false
                                    try {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull {
                                                it.id == down.id
                                            } ?: break
                                            if (change.changedToUp()) {
                                                if (inCancel) onVoiceRecordCancel()
                                                else onVoiceRecordEnd()
                                                break
                                            }
                                            val deltaY = change.position.y - down.position.y
                                            val nowInCancel = deltaY < -cancelThresholdPx
                                            if (nowInCancel != inCancel) {
                                                inCancel = nowInCancel
                                                onVoiceRecordZoneChange(inCancel)
                                            }
                                        }
                                    } catch (_: CancellationException) {
                                        onVoiceRecordCancel()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = btnText,
                            style = Theme.typography.bodyMedium,
                            color = btnTextColor,
                        )
                    }
                } else {
                    AppleEmojiInput(
                        value = text,
                        onValueChange = onTextChange,
                        controller = emojiEditor,
                        // 不给占位文案。聊天页的输入框摆在会话下方、两侧是语音和表情按钮，
                        // 它是什么已经无需再说一遍；一句「输入消息...」只是让空框里永远挂着
                        // 一行灰字。微信和 Telegram 的输入框也都是空的。
                        // 「这里能打字」改由边框传达，由专用输入包装绘制。
                        // 没有边框时，muted 底色和输入栏背景太接近，整条看起来是一片背景
                        // 而不是一个可点的输入框。
                        modifier = Modifier.weight(1f).then(
                            if (obstacle == null) Modifier else Modifier.onSizeChanged {
                                // Do not feed the constrained viewport back as the natural row height.
                                if (placement.maxEditorHeight == null) editorHeight = with(density) { it.height.toDp() }
                            }
                        ).then(
                            if (heightCap != null && heightCap.isFinite() && heightCap >= inputControlHeight.value)
                                Modifier.heightIn(max = heightCap.dp) else Modifier
                        ),
                        maxLines = 8,
                        // 单行要和「按住 说话」**一样高**（inputControlHeight），否则语音/键盘
                        // 切换时整条栏子会跳，两侧按钮也对不齐中线。
                        //
                        // 🔴 用 minHeight 钉死，不要拿 verticalPadding 去凑：原生文本行盒比
                        // lineHeight 高（19sp 实测约 20.7dp），按内边距凑的高度总会偏。内边距
                        // 必须小到让单行的自然高度低于 minHeight（8 × 2 + 20.7 ≈ 36.7），
                        // minHeight 才起作用；它只决定多行时的上下留白。
                        minHeight = inputControlHeight,
                        verticalPadding = 8.dp,
                        lineHeight = 19.sp,
                        autoFocus = pendingAutoFocus && !stickerSearchActive,
                        enabled = !stickerSearchActive,
                        focusRequester = inputFocusRequester,
                        onFocusChanged = { focused ->
                            logMessageInputBar(
                                "focusChanged focused=$focused panelMode=$panelMode displayed=$displayedPanelMode pending=$pendingPanelMode reserve=$reservePanelHost overlayReserve=$overlayReservedPanelHost keyboard=${keyboardHeight.value}"
                            )
                            inputFocused = focused
                            if (focused && !stickerSearchActive) {
                                pendingAutoFocus = false
                                if (displayedPanelMode != InputPanelMode.NONE || pendingPanelMode != null) {
                                    transitionPanelToKeyboard()
                                }
                            }
                        },
                    )
                }

                HorizontalSpacer(8.dp)

                // 右侧：表情
                CircleIconButton(
                    modifier = Modifier.padding(bottom = inputButtonInset).testTag(com.netonstream.privchat.ui.sticker.StickerPanelTestTags.Toggle),
                    // 笑脸，不是桃心：这个按钮开的是表情面板，桃心表达的是"喜欢/收藏"。
                    //
                    // 用 App 自带的 emoji_face 而不是 Phosphor 的 smiley：后者自带一圈脸廓，
                    // 而按钮本身已经是个圆底，两个圆套在一起，在 20dp 上糊成一团。这个只画
                    // 两只眼睛和一张嘴（就是竖过来的 `:)`），小尺寸下才看得清。
                    // 自有图标的落地方式见 DESIGN_SYSTEM_SPEC 11.4。
                    icon = PrivChatIcons.emojiFace,
                    onClick = {
                    if (panelMode == InputPanelMode.STICKER || displayedPanelMode == InputPanelMode.STICKER ||
                        panelMode == InputPanelMode.EMOJI || displayedPanelMode == InputPanelMode.EMOJI) {
                        closeAllPanels()
                    } else {
                        requestPanel(InputPanelMode.STICKER)
                        }
                        if (voiceMode) voiceMode = false
                    }
                )

                HorizontalSpacer(8.dp)

                // 右侧：有文字时显示发送按钮，否则显示 ➕
                if (text.isNotBlank()) {
                    Button(
                        text = strings.messageSend,
                        theme = ButtonTheme.PRIMARY,
                        size = ButtonSize.SMALL,
                        disabled = loading,
                        loading = loading,
                        onClick = { onSend() },
                        // 显式绑定到两侧控件的高度：光靠 SMALL 恰好等于 inputButtonSize 是
                        // 巧合，token 一调整这里就又高出一截。
                        modifier = Modifier
                            .padding(bottom = inputButtonInset)
                            .height(inputButtonSize),
                    )
                } else {
                CircleIconButton(
                    modifier = Modifier.padding(bottom = inputButtonInset),
                    icon = Icons.plus,
                    onClick = {
                    if (panelMode == InputPanelMode.PLUS || displayedPanelMode == InputPanelMode.PLUS) {
                        closeAllPanels()
                    } else {
                        requestPanel(InputPanelMode.PLUS)
                        }
                        if (voiceMode) voiceMode = false
                    }
                )
                }
            }
        }

        if (displayedPanelMode != InputPanelMode.NONE || pendingPanelMode != null || reservePanelHost) {
            if (overlayReservedPanelHost && displayedPanelMode == InputPanelMode.NONE) {
                // 过渡期间用键盘等高的占位，防止输入框位置跳变
                VerticalSpacer(panelTopSpacing)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(effectivePanelHeight)
                        .alpha(0f)
                )
            } else {
                VerticalSpacer(panelTopSpacing)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(panelHostHeight)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.background)
                        // Consume background taps without merging every sticker into one AX button.
                        .pointerInput(Unit) { detectTapGestures(onTap = {}) }
                ) {
                    if (displayedPanelMode == InputPanelMode.STICKER || displayedPanelMode == InputPanelMode.EMOJI) {
                        // Built-in accounts have no platform sticker catalog.
                        if (StickerUiBridge.catalog?.session == null) {
                            AppleEmojiPicker(
                                onSelect = { emojiEditor.insert(it) },
                                onDelete = { emojiEditor.deleteBackward() },
                                deleteLabel = strings.delete,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            com.netonstream.privchat.ui.sticker.StickerPanel(
                                onSend = onSticker,
                                onSearchActiveChange = { active ->
                                    stickerSearchActive = active
                                    if (active) pendingAutoFocus = false
                                },
                            )
                        }
                    }

                    if (displayedPanelMode == InputPanelMode.PLUS) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                        ) {
                            Swiper(
                                itemCount = plusPages.size.coerceAtLeast(1),
                                loop = false,
                                autoPlay = false,
                                navigation = if (plusPages.size > 1) SwiperNavigation.DOTS else SwiperNavigation.NONE,
                                indicatorPosition = SwiperIndicatorPosition.OUTSIDE_BOTTOM,
                                height = 180.dp,
                            ) { pageIndex ->
                                val pageActions = plusPages.getOrElse(pageIndex) { emptyList() }
                                Column(modifier = Modifier.fillMaxSize()) {
                                    for (row in 0..1) {
                                        // 每格恒占 1/4 宽，空位也占位——这样第二行不满 4 个时，
                                        // 列位置仍然跟第一行一一对齐。
                                        //
                                        // 原来是 SpaceBetween + 缺位补一个写死 78.dp 的 Spacer，
                                        // 而 PlusActionItem 实际宽 96.dp。SpaceBetween 分配的是**剩余
                                        // 空间**而不是等分列宽，于是第二行少 2×18dp 内容、多出 36dp
                                        // 剩余空间摊到间隙里，整行的列位置就跟第一行错开了。
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            for (col in 0..3) {
                                                val idx = row * 4 + col
                                                val action = pageActions.getOrNull(idx)
                                                Box(
                                                    modifier = Modifier.weight(1f),
                                                    contentAlignment = Alignment.TopCenter,
                                                ) {
                                                    if (action != null) {
                                                        PlusActionItem(
                                                            icon = action.icon,
                                                            text = action.text,
                                                            onClick = {
                                                                dispatchChatAttachmentAction(
                                                                    dismiss = {
                                                                        pendingAutoFocus = false
                                                                        closeAllPanels()
                                                                        focusManager.clearFocus(force = true)
                                                                        keyboardController?.hide()
                                                                    },
                                                                    action = action.onClick,
                                                                )
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (row == 0) VerticalSpacer(12.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        VerticalSpacer(8.dp)
        Box(modifier = Modifier.padding(bottom = effectiveBottomPadding))
    }
}

/**
 * 录音浮层（微信式）
 *
 * 🔴 波形必须由**真实音量**驱动。上一版是 `sin(t)` 画的：说不说话、捂住麦克风，动画
 * 一模一样——那不是波形，是个装饰。这里每 [SAMPLE_MS] 取一次 [amplitude] 推进队列，
 * 柱子从右往左走，跟着说话起伏；拿不到 provider 时退化成静止的低幅，而不是假装在动。
 *
 * 配色也换掉了那块绿：微信是深灰半透明气泡，取消态才转成红色并显示垃圾桶。绿色在
 * 这里既不是品牌色，也不表达任何状态。
 */
@Composable
private fun VoiceRecordingOverlay(
    recordingState: VoiceRecordingState,
    amplitude: (() -> Float)? = null,
    modifier: Modifier = Modifier,
) {
    val isCancel = recordingState == VoiceRecordingState.CANCEL_ZONE
    val cardColor = if (isCancel) Color(0xF2E0453C) else Color(0xF22B2B2E)
    val strings = PrivChatI18n.current

    // 最近若干次采样，右侧是最新的一帧。
    val levels = remember { mutableStateListOf<Float>().apply { repeat(BAR_COUNT) { add(0f) } } }

    LaunchedEffect(recordingState, amplitude) {
        if (recordingState == VoiceRecordingState.IDLE || amplitude == null) return@LaunchedEffect
        while (true) {
            val level = amplitude().coerceIn(0f, 1f)
            levels.removeAt(0)
            levels.add(level)
            delay(SAMPLE_MS)
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66000000)),
        )

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(cardColor)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isCancel) {
                Icon(Icons.trash, size = 34.dp, tint = Color.White)
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(44.dp),
                ) {
                    levels.forEach { level ->
                        // 上下对称的一根柱子：最矮 4dp（静音时是一条线，不是消失）。
                        val h = (4f + level * 38f).coerceIn(4f, 42f)
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(h.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(Color.White.copy(alpha = 0.92f)),
                        )
                    }
                }
            }
            VerticalSpacer(12.dp)
            Text(
                text = if (isCancel) strings.voiceReleaseToCancel else strings.voiceReleaseToSend,
                style = Theme.typography.label,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

/** 波形柱子数量，和采样间隔一起决定"一屏"覆盖多长时间（约 1.7s）。 */
private const val BAR_COUNT = 21
private const val SAMPLE_MS = 80L

@Composable
private fun CircleIconButton(
    icon: IconSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // 与 inputButtonSize 同值：这几个按钮都住在输入栏那一行里。
    size: Dp = 36.dp,
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(size),
        theme = ButtonTheme.DEFAULT,
        shape = ButtonShape.CIRCLE,
        size = ButtonSize.SMALL,
        iconWidget = { Icon(icon, size = 18.dp, tint = Theme.colors.foreground) },
    )
}

internal fun dispatchChatAttachmentAction(dismiss: () -> Unit, action: () -> Unit) {
    // Clear local transition/reservation state before a picker or modal takes over.
    dismiss()
    action()
}

private data class PlusAction(
    val icon: IconSource,
    val text: String,
    val onClick: () -> Unit,
)

@Composable
private fun PlusActionItem(
    icon: IconSource,
    text: String,
    onClick: () -> Unit,
) {
    val colors = Theme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        // 宽度由外层的 1/4 栅格决定，不再自带固定宽：窄屏上 1/4 可能小于 96dp，
        // 写死会撑破格子。
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.muted),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, size = 22.dp, tint = colors.foreground)
        }
        VerticalSpacer(6.dp)
        Text(text = text, style = Theme.typography.label, color = colors.mutedForeground)
    }
}

/**
 * 给消息气泡包一层长按菜单：统一处理 Policy 查询、回调 dispatch、reaction 展开。
 *
 * 撤回消息走 [SystemMessageRow]、正常气泡走常规渲染路径，
 * 两条路径共用同一套 action dispatcher 逻辑，因此抽到这个 helper。
 */
@Composable
private fun MessageActionsWrapper(
    message: MessageEntry,
    isSelf: Boolean,
    onRequestForward: ((MessageEntry) -> Unit)? = null,
    onReply: ((MessageEntry) -> Unit)? = null,
    onReportMessage: ((MessageEntry) -> Unit)? = null,
    canPin: Boolean = false,
    isPinned: Boolean = false,
    canUnpin: Boolean = canPin,
    onPinMessage: ((MessageEntry, Boolean) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val strings = PrivChatI18n.strings
    val scope = rememberCoroutineScope()

    // 群已读明细（READ_STATUS_SPEC §6.5）：只有自己发的、未撤回的**群**消息才有
    // 「N 人已读」这一项，且只有服务端认得的 server_message_id 才查得动。
    // 私聊不进这条路径：一对一的已读就是气泡上那个状态，再列一个"1 人已读"没有信息量。
    val serverMessageId = message.serverMessageId
    val canQueryReadDetail = isSelf &&
        message.channelType == GROUP_CHANNEL_TYPE &&
        !message.isRevoked &&
        serverMessageId != null
    var readStats by remember(message.id) { mutableStateOf<MessageReadStatsView?>(null) }
    var showReadReceipts by remember(message.id) { mutableStateOf(false) }

    val ctx = MessageActionPolicy.Context(
        message = message,
        isSelf = isSelf,
        nowMs = currentTimeMillis(),
        canPin = canPin,
        isPinned = isPinned,
        canUnpin = canUnpin,
    )
    val menuActions = MessageActionPolicy.menuActions(ctx).map { kind ->
        kind.toMessageAction(message, strings) {
            when (kind) {
                MessageActionKind.Copy -> {
                    when (message.contentType()) {
                        ContentMessageType.TEXT -> {
                            val text = message.parsedContent.text.orEmpty()
                            if (text.isNotEmpty()) {
                                ClipboardBridge.setText(text)
                                Toast.success(strings.messageCopied)
                            }
                        }
                        ContentMessageType.LINK -> {
                            val url = message.parsedContent.linkUrl
                                ?: message.parsedContent.text.orEmpty()
                            if (url.isNotEmpty()) {
                                ClipboardBridge.setText(url)
                                Toast.success(strings.messageCopied)
                            }
                        }
                        else -> { /* Policy 不会派发到其他类型 */ }
                    }
                }
                MessageActionKind.SaveImage -> {
                    scope.launch {
                        val localPath = resolveLocalImagePath(message)
                        if (localPath == null) {
                            Toast.error(strings.messageSaveFailedNotDownloaded)
                            return@launch
                        }
                        Toast.show(strings.messageSaving)
                        val result = withContext(Dispatchers.Default) {
                            MediaSaver.saveImage(localPath)
                        }
                        result.fold(
                            onSuccess = { Toast.success(strings.messageSavedToAlbum) },
                            onFailure = { Toast.error(UserFacingError.message(it, PrivChatI18n.current.saveFailed)) },
                        )
                    }
                }
                MessageActionKind.Recall -> {
                    scope.launch {
                        if (message.status == MessageStatus.Failed) {
                            withContext(Dispatchers.Default) {
                                PrivChat.client.deleteMessageLocal(message.id)
                            }.onSuccess { PrivChat.removeMessage(message.id) }
                                .onFailure { error ->
                                    Toast.error(UserFacingError.message(error, strings.networkError))
                                }
                        } else {
                            // 撤回之前把正文留下来：撤回之后本地只剩一条提示，正文就没了，
                            // 而撤回最常见的原因就是打错一个字。
                            if (message.messageType == 0) {
                                message.parsedContent.text?.let {
                                    RecallDrafts.remember(message.id, it)
                                }
                            }
                            withContext(Dispatchers.Default) {
                                PrivChat.client.revokeMessage(message.id)
                            }.onFailure { error ->
                                Toast.error(UserFacingError.message(error, strings.networkError))
                            }
                        }
                    }
                }
                MessageActionKind.DeleteLocal -> {
                    scope.launch {
                        withContext(Dispatchers.Default) {
                            PrivChat.client.deleteMessageLocal(message.id)
                        }.onSuccess { PrivChat.removeMessage(message.id) }
                            .onFailure { error ->
                                Toast.error(UserFacingError.message(error, strings.networkError))
                            }
                    }
                }
                MessageActionKind.Forward -> {
                    val handler = onRequestForward
                    if (handler != null) {
                        handler(message)
                    } else {
                        Toast.show(strings.featureForwardComingSoon)
                    }
                }
                MessageActionKind.Reply -> {
                    val handler = onReply
                    if (handler != null) handler(message) else Toast.show(strings.featureReplyComingSoon)
                }
                MessageActionKind.Pin -> onPinMessage?.invoke(message, true)
                MessageActionKind.Unpin -> onPinMessage?.invoke(message, false)
                MessageActionKind.Select -> Toast.show(strings.featureSelectComingSoon)
                MessageActionKind.Report -> {
                    val handler = onReportMessage
                    if (handler != null) handler(message) else Toast.show(strings.featureReportUnavailable)
                }
            }
        }
    }

    val stickerCatalog = com.netonstream.privchat.ui.sticker.StickerUiBridge.catalog
    val stickerSession = stickerCatalog?.session
    val stickerAccount by PrivChat.currentUserId.collectAsState()
    val stickerContent = message.parsedContent
    val favoriteStickerId = stickerContent.stickerId?.takeIf {
        !isSelf && !message.isRevoked && stickerContent.type == MessageType.STICKER &&
            stickerSession != null && stickerSession.account == stickerAccount &&
            com.netonstream.privchat.ui.sticker.canResolveStickerPag(
                it, stickerContent.attachmentUrl, stickerSession.platform,
            )
    }
    var stickerIsFavorite by remember(message.id, favoriteStickerId, stickerCatalog, stickerSession) {
        mutableStateOf<Boolean?>(null)
    }
    var stickerFavoriteBusy by remember(message.id, stickerCatalog, stickerSession) { mutableStateOf(false) }
    var stickerFavoriteLookup by remember(message.id, stickerCatalog, stickerSession) {
        mutableStateOf<kotlinx.coroutines.Job?>(null)
    }
    fun ownsStickerSession(): Boolean = stickerSession != null &&
        com.netonstream.privchat.ui.sticker.StickerUiBridge.catalog === stickerCatalog &&
        stickerCatalog?.session == stickerSession && PrivChat.currentUserId.value == stickerSession.account

    val stickerLibraryStrings = com.netonstream.privchat.ui.i18n.stickerLibraryStrings(PrivChatI18n.languageTag)
    val favoriteAction = if (favoriteStickerId != null && stickerCatalog != null) {
        MessageAction(
            label = if (stickerIsFavorite == true) stickerLibraryStrings.removeFavorite else stickerLibraryStrings.favorite,
            icon = Icons.star,
            disabled = stickerIsFavorite == null || stickerFavoriteBusy,
            onClick = {
                if (ownsStickerSession() && !stickerFavoriteBusy && stickerIsFavorite != null) {
                    val remove = stickerIsFavorite == true
                    stickerFavoriteBusy = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.Default) {
                                if (!ownsStickerSession()) throw CancellationException("sticker session changed")
                                if (remove) stickerCatalog.removeFavorite(favoriteStickerId)
                                else stickerCatalog.addFavorite(favoriteStickerId)
                            }
                            if (ownsStickerSession()) stickerIsFavorite = !remove
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            if (ownsStickerSession()) Toast.error(UserFacingError.message(error, strings.networkError))
                        } finally {
                            stickerFavoriteBusy = false
                        }
                    }
                }
            },
        )
    } else null

    val canReact = MessageActionPolicy.canReact(ctx)
    val reactions = if (canReact) DefaultMessageReactions else emptyList()
    val onReaction: ((String) -> Unit)? = if (canReact) {
        { emoji ->
            scope.launch {
                val result = withContext(Dispatchers.Default) {
                    PrivChat.client.addReaction(message.id, emoji)
                }
                result.onSuccess {
                    // 刷新单条消息的 reactions 列表，驱动气泡下方 chips 更新。
                    withContext(Dispatchers.Default) {
                        PrivChat.client.reactions(message.channelId, message.id)
                    }.onSuccess { chips -> PrivChat.setMessageReactions(message.id, chips) }
                }.onFailure { error ->
                    Toast.error(UserFacingError.message(error, strings.networkError))
                }
            }
        }
    } else {
        null
    }

    // 已读入口排在**最后一项**。它是状态不是动作，放在动作之间会被误点；
    // 而且它是异步查回来才出现的，排在前面会让已经瞄准某一项的手指位移。
    // 人数为 0 时不显示——"0 人已读"只会让人以为功能坏了。
    // 过期的消息服务端会拒，stats 拿不到，这一项自然不出现。
    val readEntryAction = readStats
        ?.takeIf { it.readCount > 0u }
        ?.let { stats ->
            MessageAction(
                label = strings.readByMenuEntry.withArgs(stats.readCount.toInt()),
                icon = Icons.eye,
                onClick = { showReadReceipts = true },
            )
        }

    if (showReadReceipts && serverMessageId != null) {
        ReadReceiptsSheet(
            visible = true,
            serverMessageId = serverMessageId,
            channelId = message.channelId,
            onDismiss = { showReadReceipts = false },
        )
    }

    MessageActionsMenu(
        actions = menuActions + listOfNotNull(favoriteAction, readEntryAction),
        modifier = Modifier.widthIn(max = 260.dp).then(
            serverMessageId?.let { Modifier.testTag(PinTestTags.source(it)) } ?: Modifier),
        reactions = reactions,
        onReaction = onReaction,
        isSelf = isSelf,
        pointerInputKey = message.id,
        onMenuOpen = {
            if (favoriteStickerId != null && stickerCatalog != null && !stickerFavoriteBusy && ownsStickerSession()) {
                stickerFavoriteLookup?.cancel()
                stickerIsFavorite = null
                stickerFavoriteLookup = scope.launch {
                    try {
                        val favorites = withContext(Dispatchers.Default) {
                            if (!ownsStickerSession()) throw CancellationException("sticker session changed")
                            stickerCatalog.favorites()
                        }
                        if (ownsStickerSession()) stickerIsFavorite = favorites.any { it.stickerId == favoriteStickerId }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        // A failed membership lookup must not prevent an idempotent add.
                        if (ownsStickerSession()) stickerIsFavorite = false
                    }
                }
            }
            if (canQueryReadDetail && serverMessageId != null) {
                scope.launch {
                    withContext(Dispatchers.Default) {
                        PrivChat.client.messageReadStats(serverMessageId, message.channelId)
                        // 失败（含窗口过期）就是"没有这一项"，不弹错误：
                        // 用户只是长按了一条消息，不是主动去查名单。
                    }.onSuccess { readStats = it }
                }
            }
        },
        bubble = content,
    )
}

/**
 * 将 Policy 产出的 [MessageActionKind] 映射为带文案 / icon / 回调的 [MessageAction]。
 *
 * 文案对 pending/sending 消息会改用"取消发送"以贴合语义（DeleteLocal 枚举同时承担"本地删除"和
 * "取消发送"两种状态，靠 [MessageEntry.status] 区分）。
 */
private fun MessageActionKind.toMessageAction(
    message: MessageEntry,
    strings: com.netonstream.privchat.ui.i18n.PrivChatStrings,
    onClick: () -> Unit,
): MessageAction = when (this) {
    MessageActionKind.Reply ->
        MessageAction(label = PrivChatI18n.current.actionReply, icon = Icons.arrowBendUpLeft, onClick = onClick)
    MessageActionKind.Copy ->
        MessageAction(label = PrivChatI18n.current.actionCopyText, icon = Icons.copy, onClick = onClick)
    MessageActionKind.SaveImage ->
        MessageAction(label = PrivChatI18n.current.actionSaveImage, icon = Icons.downloadSimple, onClick = onClick)
    MessageActionKind.Recall ->
        MessageAction(label = PrivChatI18n.current.actionRecall, icon = Icons.arrowsClockwise, onClick = onClick)
    MessageActionKind.Forward ->
        MessageAction(label = PrivChatI18n.current.actionForward, icon = Icons.arrowBendUpRight, onClick = onClick)
    MessageActionKind.Pin ->
        MessageAction(label = strings.messagePin, icon = Icons.bookmarkSimple.filled, onClick = onClick)
    MessageActionKind.Unpin ->
        MessageAction(label = strings.messageUnpin, icon = Icons.bookmarkSimple, onClick = onClick)
    MessageActionKind.DeleteLocal -> {
        val label = when (message.status) {
            MessageStatus.Pending, MessageStatus.Sending -> PrivChatI18n.current.actionCancelSend
            else -> PrivChatI18n.current.actionDeleteLocal
        }
        MessageAction(label = label, icon = Icons.trash, danger = true, onClick = onClick)
    }
    MessageActionKind.Select ->
        MessageAction(label = PrivChatI18n.current.actionSelect, icon = Icons.square, onClick = onClick)
    MessageActionKind.Report ->
        MessageAction(label = PrivChatI18n.current.actionReport, icon = Icons.flag, danger = true, onClick = onClick)
}

/**
 * 解析消息对应的本地原图绝对路径（等待逻辑在 [awaitLocalMediaPath]，图片/视频/语音共用）。
 *
 * 不阻塞 UI；失败返回 null，调用方负责 Toast 提示。
 */
private suspend fun resolveLocalImagePath(message: MessageEntry): String? =
    awaitLocalMediaPath(message)

// ==================== REPLY_SPEC 辅助 ====================

/** 引用摘要的截断长度：再长就把输入栏顶起来了。 */
private const val REPLY_SUMMARY_MAX_CHARS = 40

/**
 * REPLY_SPEC §4.2：回复态摘要文案。
 *
 * 类型 → 标签的映射只有 [previewOf] 一份（PreviewRenderer 是会话列表和这里共用的
 * 渲染单点）。这里以前抄了一份 when 分支，于是同一条语音消息在会话列表里是
 * 「[语音] 3"」、在引用条里是「[语音 3s]」，而且那份副本是硬编码中文。
 */
private fun summarizeForReply(strings: PrivChatStrings, message: MessageEntry): String {
    if (message.isRevoked) return strings.messageRevoked
    val text = strings.previewOf(message)
    return if (text.length > REPLY_SUMMARY_MAX_CHARS) {
        text.take(REPLY_SUMMARY_MAX_CHARS) + "…"
    } else {
        text
    }
}

/**
 * REPLY_SPEC §4.1：输入栏上方的引用摘要窄条。
 * 左侧 2px 主题色竖条 + 两行摘要；右侧 × 清除按钮。
 */
@Composable
private fun ReplyBar(
    message: MessageEntry,
    channelDisplayName: String,
    onDismiss: () -> Unit,
) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    val senderLabel = channelDisplayName.ifBlank { message.fromUid.toString() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.muted)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(32.dp)
                .background(colors.primary),
        )
        HorizontalSpacer(8.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.replyToPrefix.withArgs(senderLabel),
                modifier = Modifier.appleEmoji(),
                style = Theme.typography.label,
                color = colors.mutedForeground,
            )
            Text(
                text = summarizeForReply(strings, message),
                modifier = Modifier.appleEmoji(),
                style = Theme.typography.bodySmall,
                color = colors.foreground,
            )
        }
        HorizontalSpacer(8.dp)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.x, size = 16.dp, tint = colors.mutedForeground)
        }
    }
}

/**
 * REPLY_SPEC §4.3：气泡顶部的引用窄条。
 * 2px 主题色竖条 + 两行：第一行被引用方名字，第二行摘要（原消息缺失时降级为占位文案）。
 */
@Composable
private fun ReplyQuoteBanner(
    original: MessageEntry?,
    isSelf: Boolean,
    senderLabelOf: ((ULong) -> String)? = null,
    onClick: (() -> Unit)? = null,
) {
    val strings = PrivChatI18n.strings
    val colors = Theme.colors
    val summary = original?.let { summarizeForReply(strings, it) } ?: strings.replyOriginalUnavailable
    val senderText = original?.let { senderLabelOf?.invoke(it.fromUid) ?: it.fromUid.toString() }
    val foreground = if (isSelf) colors.primaryForeground else colors.foreground
    val secondary = if (isSelf) colors.primaryForeground else colors.mutedForeground
    val rowModifier = Modifier
        .padding(start = 10.dp, end = 10.dp, top = 8.dp)
        .fillMaxWidth()
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(if (senderText != null) 30.dp else 16.dp)
                .background(if (isSelf) colors.primaryForeground else colors.primary),
        )
        HorizontalSpacer(6.dp)
        Column(modifier = Modifier.weight(1f)) {
            if (senderText != null) {
                Text(
                    text = senderText,
                    modifier = Modifier.appleEmoji(),
                    style = Theme.typography.label,
                    color = secondary,
                )
            }
            Text(
                text = summary,
                modifier = Modifier.appleEmoji(),
                style = Theme.typography.bodySmall,
                color = foreground,
            )
        }
    }
}

// ==================== UX-10 @ 提及工具函数 ====================

/**
 * 一条 `@name ` 的区间记录；`end` 为 exclusive，涵盖尾随空格，用于原子删除和偏移追踪。
 */
private data class MentionSpan(val start: Int, val end: Int, val userId: ULong)

/** 一次插入操作的产出：更新后的文本与新增 span。*/
private data class MentionInsertion(val text: String, val span: MentionSpan)

/**
 * 把 [atIdx] 处的触发符 `@` 原地换成 `@<name> `（保留触发符，便于对方阅读）。
 *
 * 按下标替换而不是找最后一个 `@`：在句子中间敲 @ 时，"最后一个 @ 到末尾"会把后半句一起吃掉。
 */
/** 把 [atIdx] 处的触发符 `@` 换成一段现成的文本（用于没有 userId 的「所有人」）。 */
private fun replaceMentionTriggerWithText(text: String, atIdx: Int, inserted: String): String {
    if (atIdx !in text.indices || text[atIdx] != '@') return text
    return text.substring(0, atIdx) + inserted + text.substring(atIdx + 1)
}

private fun replaceMentionTrigger(
    text: String,
    atIdx: Int,
    name: String,
    userId: ULong,
): MentionInsertion {
    if (atIdx !in text.indices || text[atIdx] != '@') return appendMention(text, name, userId)
    val inserted = "@$name "
    val newText = text.substring(0, atIdx) + inserted + text.substring(atIdx + 1)
    return MentionInsertion(newText, MentionSpan(atIdx, atIdx + inserted.length, userId))
}

/** 头像长按直接追加 `@name `；若输入框末尾非空白，先补一个空格。*/
private fun appendMention(text: String, name: String, userId: ULong): MentionInsertion {
    val prefix = if (text.isEmpty() || text.last().isWhitespace()) text else "$text "
    val newText = "$prefix@$name "
    return MentionInsertion(newText, MentionSpan(prefix.length, newText.length, userId))
}

/**
 * 把用户编辑后的文本与旧文本/旧 span 做 diff 合并：
 * - 编辑未触碰任何 span → 原样应用，仅按增量偏移后续 span。
 * - 编辑落在 span 区间内（哪怕只咬了一口）→ 把整段 span 从 *旧文本* 中摘掉，
 *   本次用户的局部编辑一并丢弃；产生"一次 backspace 擦除整条 @mention"的手感。
 *
 * 之所以用 diff 而不是依赖光标位置，是因为 AutoResizeTextarea 只吐 `String`；
 * 只能靠新旧文本的公共前后缀推断变更区间。覆盖"末尾退格"主场景足矣。
 */
private fun resolveMentionEdit(
    oldText: String,
    newText: String,
    oldSpans: List<MentionSpan>,
): Pair<String, List<MentionSpan>> {
    if (oldText == newText) return newText to oldSpans
    val minLen = minOf(oldText.length, newText.length)
    var p = 0
    while (p < minLen && oldText[p] == newText[p]) p++
    var s = 0
    while (s < minLen - p && oldText[oldText.length - 1 - s] == newText[newText.length - 1 - s]) s++
    val changeEndOld = oldText.length - s
    val delta = newText.length - oldText.length
    val damaged = oldSpans.filter { it.end > p && it.start < changeEndOld }
    if (damaged.isEmpty()) {
        val shifted = oldSpans.map { span ->
            if (span.end <= p) span
            else MentionSpan(span.start + delta, span.end + delta, span.userId)
        }
        return newText to shifted
    }
    var output = oldText
    for (span in damaged.sortedByDescending { it.start }) {
        output = output.removeRange(span.start, span.end)
    }
    val survivors = oldSpans
        .filter { it !in damaged }
        .map { span ->
            val removedBefore = damaged
                .filter { it.end <= span.start }
                .sumOf { it.end - it.start }
            MentionSpan(span.start - removedBefore, span.end - removedBefore, span.userId)
        }
    return output to survivors
}

@Composable
private fun PagingHint(
    feedback: TimelineFeedback,
    strings: PrivChatStrings,
    history: Boolean,
    onRetry: () -> Unit,
) {
    val failed = feedback.status == TimelineFeedback.Status.Failed
    if (feedback.visible) {
        Box(Modifier.fillMaxSize().padding(vertical = 12.dp), contentAlignment = if (history) Alignment.TopCenter else Alignment.BottomCenter) {
            val colors = Theme.colors
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, colors.mutedForeground.copy(alpha = 0.2f), shape)
                    .then(if (failed) Modifier.testTag(if (history) "timeline.history.retry" else "timeline.retry").clickable {
                        onRetry()
                    } else Modifier)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (failed) strings.retry else strings.loading,
                    style = Theme.typography.label,
                    color = colors.primary,
                )
            }
        }
    }
}
