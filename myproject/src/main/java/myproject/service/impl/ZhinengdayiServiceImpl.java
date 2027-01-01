package myproject.service.impl;

import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.unfbx.sparkdesk.SparkDeskClient;
import com.unfbx.sparkdesk.constant.SparkDesk;
import com.unfbx.sparkdesk.entity.*;
import com.unfbx.sparkdesk.listener.ChatListener;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import myproject.common.impl.BaseServiceImpl;
import myproject.common.page.PageResult;
import myproject.common.utils.DateUtils;
import myproject.common.utils.ExcelUtils;
import myproject.common.utils.GloabUtils;
import myproject.convert.ZhinengdayiConvert;
import myproject.dao.ZhinengdayiDao;
import myproject.entity.ZhinengdayiEntity;
import myproject.query.ZhinengdayiQuery;
import myproject.service.ZhinengdayiService;
import myproject.vo.ZhinengdayiVO;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 智能答疑
 */
@Service
@AllArgsConstructor
public class ZhinengdayiServiceImpl extends BaseServiceImpl<ZhinengdayiDao, ZhinengdayiEntity> implements ZhinengdayiService {
	public static final String appid = "410967f5";
	public static final String apiKey = "ef4a86ce76058f72ca1f9fe97c0318dd";
	public static final String apiSecret = "YWQ1OGZmOTQwZWFlZDg0MDJhYzZkNDlj";

	@Override
	public PageResult<ZhinengdayiVO> page(ZhinengdayiQuery query) {
		IPage<ZhinengdayiEntity> page = baseMapper.selectPage(getPage(query), getWrapper(query));
		return new PageResult<>(ZhinengdayiConvert.INSTANCE.convertList(page.getRecords()), page.getTotal());
	}

	@Override
	public List<ZhinengdayiVO> queryList(ZhinengdayiQuery query) {
		query.setUserid(GloabUtils.getUserId());
		return ZhinengdayiConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
	}

	private LambdaQueryWrapper<ZhinengdayiEntity> getWrapper(ZhinengdayiQuery query) {
		LambdaQueryWrapper<ZhinengdayiEntity> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(null != query.getId(), ZhinengdayiEntity::getId, query.getId());
		wrapper.eq(null != query.getUserid(), ZhinengdayiEntity::getUserid, query.getUserid());
		wrapper.eq(StringUtils.isNotEmpty(query.getUsername()), ZhinengdayiEntity::getUsername, query.getUsername());
		wrapper.eq(StringUtils.isNotEmpty(query.getQuestion()), ZhinengdayiEntity::getQuestion, query.getQuestion());
		wrapper.eq(StringUtils.isNotEmpty(query.getAnswer()), ZhinengdayiEntity::getAnswer, query.getAnswer());
		wrapper.eq(StringUtils.isNotEmpty(query.getAvatarurl()), ZhinengdayiEntity::getAvatarurl, query.getAvatarurl());
		wrapper.between(ArrayUtils.isNotEmpty(query.getAddtime()), ZhinengdayiEntity::getAddtime, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[0] : null, ArrayUtils.isNotEmpty(query.getAddtime()) ? query.getAddtime()[1] : null);
		return wrapper;
	}

	@Override
	public String save(ZhinengdayiVO vo) {
		StringBuilder sb = new StringBuilder();
		SparkDeskClient sparkDeskClient = SparkDeskClient.builder()
				.host(SparkDesk.SPARK_API_HOST_WS_V1_1)
				.appid(appid)
				.apiKey(apiKey)
				.apiSecret(apiSecret)
				.build();
		//构建请求参数
		InHeader header = InHeader.builder().uid(UUID.randomUUID().toString().substring(0, 10)).appid(appid).build();
		Parameter parameter = Parameter.builder().chat(Chat.builder().domain("lite").maxTokens(2048).temperature(0.3).build()).build();
		List<Text> text = new ArrayList<>();
		text.add(Text.builder().role(Text.Role.USER.getName()).content(vo.getQuestion()).build());
		InPayload payload = InPayload.builder().message(Message.builder().text(text).build()).build();
		AIChatRequest aiChatRequest = AIChatRequest.builder().header(header).parameter(parameter).payload(payload).build();
		//发送请求
		sparkDeskClient.chat(new ChatListener(aiChatRequest) {
			//异常回调
			@SneakyThrows
			@Override
			public void onChatError(AIChatResponse aiChatResponse) {
				log.warn(String.valueOf(aiChatResponse));
			}

			//输出回调
			@Override
			public void onChatOutput(AIChatResponse aiChatResponse) {

				for (Text text : aiChatResponse.getPayload().getChoices().getText()) {
					sb.append(text.getContent());
				}
				System.out.println("content: " + aiChatResponse);
			}

			//会话结束回调
			@Override
			public void onChatEnd() {
				vo.setAnswer(sb.toString());
				ZhinengdayiEntity entity = ZhinengdayiConvert.INSTANCE.convert(vo);
				baseMapper.insert(entity);
				System.out.println("当前会话结束了");
			}

			//会话结束 获取token使用信息回调
			@Override
			public void onChatToken(Usage usage) {
				System.out.println("token 信息：" + usage);
			}
		});
		return sb.toString();
	}

	@Override
	public void update(ZhinengdayiVO vo) {
		ZhinengdayiEntity entity = ZhinengdayiConvert.INSTANCE.convert(vo);
		updateById(entity);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(List<Long> idList) {
		removeByIds(idList);
	}

	@Override
	@SneakyThrows
	public void export(ZhinengdayiQuery query) {
		List<ZhinengdayiVO> list = ZhinengdayiConvert.INSTANCE.convertList(baseMapper.selectList(getWrapper(query)));
		// 写到浏览器打开
		ExcelUtils.excelExport(ZhinengdayiVO.class, "智能答疑" + DateUtils.format(new Date()), null, list);
	}

	@Override
	public List<Map<String, Object>> selectValue(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper) {
		return baseMapper.selectValue(params, wrapper);
	}

	@Override
	public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper) {
		return baseMapper.selectTimeStatValue(params, wrapper);
	}

	@Override
	public List<Map<String, Object>> selectGroup(Map<String, Object> params, LambdaQueryWrapper<ZhinengdayiEntity> wrapper) {
		return baseMapper.selectGroup(params, wrapper);
	}
}