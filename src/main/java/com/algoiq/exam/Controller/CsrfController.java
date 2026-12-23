package com.algoiq.exam.Controller;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
public class CsrfController {
	@GetMapping("/csrf")
	public CsrfToken csrf(CsrfToken token) {
		return new org.springframework.security.web.csrf.DefaultCsrfToken(
			token.getHeaderName(), token.getParameterName(), token.getToken());
	}
}
