package com.tongxin.smartmall.utils;

import lombok.experimental.UtilityClass;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.function.Consumer;

/**
 * @Title: TxCallbackUtils
 * @Author: HanZizzz
 * @Package: com.tongxin.smartmall.utils
 * @Date: 2026/2/2 20:29
 * @Description: 通用事务回调工具类
 */
@UtilityClass
public class TxCallbackUtils {
	/**
	 * 注册事务回调（支持 afterCommit 和 afterCompletion）
	 *
	 * @param afterCommitAction   事务提交成功后执行（可为 null）
	 * @param afterCompletionAction 事务结束后执行（无论成功/失败，可为 null）
	 */
	public static void register(
			Runnable afterCommitAction,
			Consumer<Integer> afterCompletionAction
	) {
		if (!TransactionSynchronizationManager.isActualTransactionActive()) {
			// 非事务环境：直接执行 afterCommit
			if (afterCommitAction != null) {
				afterCommitAction.run();
			}
			if (afterCompletionAction != null) {
				afterCompletionAction.accept(TransactionSynchronization.STATUS_COMMITTED);
			}
			return;
		}

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				if (afterCommitAction != null) {
					afterCommitAction.run();
				}
			}

			@Override
			public void afterCompletion(int status) {
				if (afterCompletionAction != null) {
					afterCompletionAction.accept(status);
				}
			}
		});
	}

	/**
	 * 仅注册 afterCommit 回调
	 */
	public static void afterCommit(Runnable action) {
		register(action, null);
	}

	/**
	 * 仅注册 afterCompletion 回调
	 */
	public static void afterCompletion(Consumer<Integer> action) {
		register(null, action);
	}
}
