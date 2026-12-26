package org.mrbag.LinkCompresor.Controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.websocket.server.PathParam;

import org.mrbag.LinkCompresor.LinkRepository;
import org.mrbag.LinkCompresor.Entity.KeyLinkAttach;
import org.mrbag.LinkCompresor.Entity.Link;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class APIController {

	private static final Logger log = LoggerFactory.getLogger(APIController.class);

	LinkRepository repo;

	@Autowired
	public void setRepo(LinkRepository repo) {
		this.repo = repo;
	}

	@GetMapping("/api/health")
	public ResponseEntity<Boolean> getHealthApp() {
		try (RedisConnection connection = repo.getAlias().getConnectionFactory().getConnection()) {
			if ("PONG".equalsIgnoreCase(connection.ping())) {
				return ResponseEntity.ok(true);
			}
		} catch (RuntimeException e) {
			log.warn("Redis alias health check failed", e);
		}
		return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(false);
	}

	@GetMapping("/api/*/{id}")
	@ResponseBody
	public KeyLinkAttach getLinkInfo(@PathParam("id") String id) {
		return repo.get(id);
	}

	@PostMapping("/api/*/")
	@ResponseBody
	public KeyLinkAttach putLink(@RequestBody Link link) {
		return new KeyLinkAttach(repo.put(link), link);
	}

}
