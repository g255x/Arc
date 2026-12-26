package me.g255.arc.client.satin.uniform;

public interface UniformFinder {
   Uniform1i findUniform1i(String shader199);

   Uniform2i findUniform2i(String shader200);

   Uniform3i findUniform3i(String shader201);

   Uniform4i findUniform4i(String shader202);

   Uniform1f findUniform1f(String shader203);

   Uniform2f findUniform2f(String shader204);

   Uniform3f findUniform3f(String shader205);

   Uniform4f findUniform4f(String shader206);

   UniformMat4 findUniformMat4(String shader207);

   SamplerUniform findSampler(String shader208);
}
