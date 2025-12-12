package com.bbva.kpda.lib.rx03;

import com.bbva.elara.configuration.manager.application.ApplicationConfigurationService;
import com.bbva.elara.domain.transaction.Context;
import com.bbva.elara.domain.transaction.ThreadContext;
import com.bbva.kpda.lib.rx03.impl.KPDARX03Impl;
import com.bbva.pbgh.dto.accountindicators.Indicator;
import com.bbva.pbgh.lib.rx3t.PBGHRX3T;

import static org.mockito.Matchers.anyString;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.aop.framework.Advised;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
		"classpath:/META-INF/spring/KPDARX03-app.xml",
		"classpath:/META-INF/spring/KPDARX03-app-test.xml",
		"classpath:/META-INF/spring/KPDARX03-arc.xml",
		"classpath:/META-INF/spring/KPDARX03-arc-test.xml" })
public class KPDARX03Test {

	@Spy
	private Context context;

	@InjectMocks
	private KPDARX03Impl kpdaRX03;
	
	@Mock
	private PBGHRX3T pbghRX3T;

	@Mock
	private ApplicationConfigurationService applicationConfigurationService;

	@Before
	public void setUp() throws Exception {
		MockitoAnnotations.initMocks(this);
		context = new Context();
		ThreadContext.set(context);
		getObjectIntrospection();
	}
	
	private Object getObjectIntrospection() throws Exception{
		Object result = this.kpdaRX03;
		if(this.kpdaRX03 instanceof Advised){
			Advised advised = (Advised) this.kpdaRX03;
			result = advised.getTargetSource().getTarget();
		}
		return result;
	}
	
	@Test
	public void executeTest(){
		Mockito.when(pbghRX3T.executeGetAccountIndicators(anyString())).thenReturn(mockIndicators());
		kpdaRX03.executeIndicators(null,null);
		Assert.assertEquals(0, context.getAdviceList().size());
	}

	@Test
	public void executeTestNull(){
		Mockito.when(pbghRX3T.executeGetAccountIndicators(anyString())).thenReturn(null);
		kpdaRX03.executeIndicators(null,null);
		Assert.assertEquals(0, context.getAdviceList().size());
	}
	
	@Test
	public void executeTestExecuteIndicatorsStandIn() {
		Mockito.when(pbghRX3T.executeGetAccountIndicators(anyString()))
			.thenReturn(mockIndicators());

		Mockito.when(applicationConfigurationService
				.getDefaultProperty(Mockito.eq("isStandIn"), Mockito.anyString()))
			.thenReturn("true");

		java.util.List<?> result = kpdaRX03.executeIndicators("123456", "999999");

		Assert.assertNotNull(result);
		Assert.assertTrue(result.isEmpty());
		Assert.assertEquals(0, context.getAdviceList().size());
	}
	
	private Indicator mockIndicators() {
		Indicator indi = new Indicator();
		indi.setIdetang("IS_TANGIBLE_ACCOUNT");
		indi.setIndtang("N");
		
		return indi;
	}
}
