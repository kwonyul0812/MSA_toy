package com.example.payment.entity;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Properties;
import java.util.Random;
import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.HibernateException;
import org.hibernate.MappingException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.enhanced.SequenceStyleGenerator;
import org.hibernate.internal.util.config.ConfigurationHelper;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.type.LongType;
import org.hibernate.type.Type;

public class SequenceIdGenerator extends SequenceStyleGenerator {

    public static final String SEQUENCE_ALIAS_PARAMETER = "sequenceAlias";
    public static final String SEQUENCE_ALIAS_DEFAULT = "EMP";

    public static final String DATE_FORMAT_PARAMETER = "dateFormat";
    public static final String DATE_FORMAT_DEFAULT = "yyMMddHHmmssSSS";

    private static final String SEQUENCE_FORMAT_DEFAULT = "%04d";

    private static final Boolean IS_LETTERS = true;
    private static final Boolean IS_NUMBERS = false;

    private Random random;

    private String seqAlias;
    private SimpleDateFormat dateFormat;

    @Override
    public Serializable generate(SharedSessionContractImplementor session,
                                 Object object) throws HibernateException {
        return new StringBuilder()
                .append(this.seqAlias)
                .append(dateFormat.format(System.currentTimeMillis()))
                .append(RandomStringUtils.random(1, IS_LETTERS, IS_NUMBERS).toUpperCase())
                .append(String.format(SEQUENCE_FORMAT_DEFAULT, random.nextInt(9999) + 1))
                .toString();
    }

    @Override
    public void configure(Type type, Properties params,
                          ServiceRegistry serviceRegistry) throws MappingException {
        super.configure(LongType.INSTANCE, params, serviceRegistry);
        this.random = new Random();
        this.seqAlias = ConfigurationHelper.getString(SEQUENCE_ALIAS_PARAMETER, params, SEQUENCE_ALIAS_DEFAULT);
        this.dateFormat = new SimpleDateFormat(ConfigurationHelper.getString(DATE_FORMAT_PARAMETER, params, DATE_FORMAT_DEFAULT));
    }

}
